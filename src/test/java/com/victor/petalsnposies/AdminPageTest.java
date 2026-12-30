package com.victor.petalsnposies;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;

@TestMethodOrder(OrderAnnotation.class)
public class AdminPageTest {
	
	private static final Path AUTH_STATE = Path.of("target/playwright-admin-auth.json");
	
	private static Playwright playwright;
	private static Browser browser;
	private BrowserContext context;
	private Page page;
	
	private Locator rowLocator(String name) {
		return page.locator("tr").filter(new Locator.FilterOptions().setHasText(name));
	}

	private Locator addFlower(String name, String sku, String description) {
		page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add item")).click();

		// Fill out required information to create a new flower item
		Locator addItemForm = page.locator("form");
		addItemForm.getByLabel("Product Name:").fill(name);
		addItemForm.getByLabel("SKU:").fill(sku);
		page.locator("button").getByText("Romance").click();
		page.locator("select").selectOption("Standard");
		Locator priceInput = addItemForm.locator("input[type='number']").first();
		priceInput.fill("20.00");
		priceInput.click();
		page.getByLabel("Image URL:").fill("url.com");
		page.getByLabel("Description: ").fill(description);
		page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("SAVE")).click();
		
		return rowLocator(name);
	}
	

	@BeforeAll
	static void setupClass() throws IOException{
		playwright = Playwright.create();
		browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setChannel("chrome").setHeadless(false));
	
		Properties props = loadLocalProps();
		String username = props.getProperty("user.username");
		String password = props.getProperty("user.password");
		
		Files.createDirectories(AUTH_STATE.getParent());
	
		try(BrowserContext loginContext = browser.newContext()){
			Page loginPage = loginContext.newPage();
			loginPage.navigate("http://localhost:5173/login");
			loginPage.getByPlaceholder("Username").fill(username);
			loginPage.getByPlaceholder("Password").fill(password);
			loginPage.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")).click();

			//Wait for post-login navigation/UI before saving sesion state
			loginPage.waitForURL("**/Admin**");
			loginContext.storageState(new BrowserContext.StorageStateOptions().setPath(AUTH_STATE));
		}
	}

	@BeforeEach
	void setupTest() {
		context = browser.newContext(new Browser.NewContextOptions().setStorageStatePath(AUTH_STATE));
		page = context.newPage();
		page.navigate("http://localhost:5173/admin");
	}
	

	@Test
	void testAddThenRemoveFlower() {

		// Click Add item button
		
		// Test to see if new flower item has been added		
		
			Locator row = addFlower("New Flower", "NEW-FLOWER", "A very real and new flower");
			assertThat(row).isVisible();
			assertThat(row).containsText("Standard");
			assertThat(row).containsText("$20");
			assertThat(row).containsText("A very real and new flower");
			assertThat(row.locator("img")).hasAttribute("src", "url.com");
	
			// Clean up
			row.locator("button").getByText("DELETE").click();
			assertThat(row).hasCount(0);
	}
	
	@Test
	void testUpdateFlower() {
		// Should use a unique identifier for name, SKU, and description so 
		// possible to remove added flower even if it does not match		
		Locator row = addFlower("Update Flower", "UPDATE-FLOWER", "A very real flower");
		row.locator("button").getByText("Update").click();
		Locator updatedItemForm = page.locator("form");
		updatedItemForm.getByLabel("Product Name:").fill("Updated Flower");
		updatedItemForm.getByLabel("SKU:").fill("UPDATED-FORM");
		page.locator("button").getByText("Birthday").click();
		page.locator("select").selectOption("Deluxe");
		page.getByLabel("Image URL:").fill("update-url.com");
		Locator priceInput = updatedItemForm.locator("input[type='number']").first();
		priceInput.fill("50.00");
		priceInput.click();
		page.getByLabel("Description: ").fill("flower is updated");
		page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("SAVE")).click();
		
		Locator resultedRow =rowLocator("Updated Flower");
		
		try{
		assertThat(resultedRow).isVisible();
		assertThat(resultedRow).containsText("Deluxe");
		assertThat(resultedRow).containsText("$50");
		assertThat(resultedRow).containsText("flower is updated");
		assertThat(resultedRow.locator("img")).hasAttribute("src", "update-url.com");	
		} finally {
			// Remove with unique identifier 
			resultedRow.locator("button").getByText("DELETE").click();
		}
		
	}
	@Test
	void testNullValue() {
		page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add item")).click();
		page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("SAVE")).click();

		// form should stay open
		assertThat(page.locator("form")).isVisible();

		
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
		try (InputStream in = AdminPageTest.class.getClassLoader()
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
