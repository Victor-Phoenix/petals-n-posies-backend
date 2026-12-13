package com.victor.petalsnposies;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.junit.Options;
import com.microsoft.playwright.junit.OptionsFactory;
import com.microsoft.playwright.junit.UsePlaywright;
import org.junit.jupiter.api.Test;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
@UsePlaywright(BrowserContextPageTest.HeadedOptions.class)
class BrowserContextPageTest {

    public static class HeadedOptions implements OptionsFactory {
        @Override
        public Options getOptions() {
            return new Options().setHeadless(false);
        }
    }

    @Test
    void showsIsolatedContextsAndPages(Browser browser) {
    	Page page = browser.newPage();
    	page.navigate("http://localhost:5173");

        System.out.println("Woah");
    	//        BrowserContext context = browser.newContext();
//
//        Page pageOne = context.newPage();
//        Page pageTwo = context.newPage();
//
//        pageOne.navigate("http://localhost:5173");
//        pageTwo.navigate("http://localhost:5173");
//
//        assertThat(pageOne.locator("body")).isVisible();
//        assertThat(pageTwo.locator("body")).isVisible();
//
//        context.close();
    }
}