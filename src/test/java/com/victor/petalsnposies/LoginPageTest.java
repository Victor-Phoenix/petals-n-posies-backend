package com.victor.petalsnposies;


import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.AriaRole;

// Not needed when setting up 
//@UsePlaywright(LoginPageTest.HeadedOptions.class)
public class LoginPageTest {

	private static Playwright playwright;
	private static Browser browser;
	private BrowserContext context;
	private Page page;

	private static final Path AUTH_STATE = Path.of("target/playwright-admin-auth.json");
	@BeforeAll
	static void setupClass() {
	

			playwright = Playwright.create();
			browser = playwright.chromium()
					.launch(new BrowserType.LaunchOptions().setChannel("chrome").setHeadless(false));
		
		
	}

	@BeforeEach
	void setupTest() {
		context = browser.newContext();
		page = context.newPage();
	}

	@Test
	void login() throws IOException {
		Properties props = loadLocalProps();
		String username = props.getProperty("user.username");
		String password = props.getProperty("user.password");
		
		Files.createDirectories(AUTH_STATE.getParent());
		page.navigate("http://localhost:5173/login");
		page.getByPlaceholder("Username").fill(username);
		page.getByPlaceholder("Password").fill(password);
	
		Response loginRes = page.waitForResponse(res -> res.url().contains("/login") && res.request().method().equals("POST"),() -> page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")).click() );
		assertEquals(200, loginRes.status(), loginRes.text());
	}

	@Test
	void unauthenticatedUserCannotAccessAdmin() {
	    try (BrowserContext guestContext = browser.newContext()) {
	        Page guestPage = guestContext.newPage();
	        guestPage.navigate("http://localhost:5173/admin");

	        // Either redirected to /login or admin controls are hidden
	        assertThat(guestPage).hasURL(Pattern.compile(".*/login.*"));
	    }
	}
	
	@AfterEach
	void teardownTest() {
		if (context != null) {
			context.close();
		}
	}

	@AfterAll
	static void teardownClass() {
		if (browser != null) {
			browser.close();
		}
		if (playwright != null) {
			playwright.close();
		}
	}

	private static Properties loadLocalProps() {
		Properties props = new Properties();
		try (InputStream in = LoginPageTest.class.getClassLoader()
				.getResourceAsStream("application-local.properties")) {
			if (in == null) {
				throw new IllegalStateException("application-local.properties not found on classpath");
			}
			props.load(in);
			return props;
		} catch (IOException e) {
			throw new RuntimeException("Failed to load application-local.properties", e);
		}
	}
}
