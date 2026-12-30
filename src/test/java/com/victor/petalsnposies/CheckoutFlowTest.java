package com.victor.petalsnposies;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.FrameLocator;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.Options;
import com.microsoft.playwright.junit.OptionsFactory;
import com.microsoft.playwright.junit.UsePlaywright;
import com.microsoft.playwright.options.AriaRole;
@UsePlaywright(CheckoutFlowTest.HeadedOptions.class)
class CheckoutFlowTest {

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
    	page.getByText("Classic Red Roses").first().click();
    	assertThat(page).hasURL(Pattern.compile("/product/\\d+$"));
    	
    	page.getByText("Standard").click();
    	Locator datePicker = page.getByPlaceholder("Please Select a Date");
    	datePicker.click();
    	page.locator(".react-datepicker__day:not(.react-datepicker__day--disabled):not(.react-datepicker__day--outside-month)")
        .first()
        .click();
    	assertThat(datePicker).not().hasValue("");
    	page.getByText("Add to Cart").click();
    	Locator cartText = page.locator("a[href='/cart'] span");
    	assertThat(cartText).hasText("1");
    	cartText.click();
    	assertThat(page).hasURL("http://localhost:5173/cart");
    	Locator checkoutBtn = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Checkout"));
    	checkoutBtn.click();
    	assertThat(page).hasURL(Pattern.compile("^https://checkout\\.stripe\\.com/g/pay/i.*"));
//    	page.getByPlaceholder("you@example.com").fill("fakeemail@email.com");
    	FrameLocator stripeFrame = page.frameLocator("iframe[title='Secure embedded form frame']");
    	Locator emailInput = stripeFrame.locator("#linkAuthentication-emailInput");;  
    			
    	emailInput.fill("fakeemail@email.com");

    	stripeFrame.locator("#shippingAddress-nameInput").fill("Real Name");
    	stripeFrame.locator("#shippingAddress-addressLine1Input").fill("Real Name");
    	stripeFrame.locator("#shippingAddress-localityInput").fill("Cool City");
    	stripeFrame.locator("#shippingAddress-administrativeAreaInput").selectOption("California");
    	stripeFrame.locator("#shippingAddress-postalCodeInput").fill("92111");
    
    	stripeFrame.locator("#shippingAddress-phoneInput").fill("8005555555");
    	stripeFrame.getByRole(AriaRole.BUTTON, new FrameLocator.GetByRoleOptions().setName("Card")).click();
    	stripeFrame.locator("#payment-numberInput").fill("4242424242424242");
    	stripeFrame.locator("#payment-expiryInput").fill("11/66");
    	stripeFrame.locator("#payment-cvcInput").fill("555");
    	stripeFrame.locator("button[type='submit']").click();
    	assertThat(page).hasURL(Pattern.compile(".*/success\\?session_id=.*"));
    }
   
}