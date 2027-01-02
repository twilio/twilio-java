package com.twilio.security;

import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Tests validation of repeated webhook form fields with fixed interoperable signatures. */
public class RequestValidatorMultiValueTest {
    private final String url = "https://mycompany.com/myapp.php?foo=1&bar=2";
    private final String signature = "83O6e2vORAoJHUNzJjDWN1jz+BA=";
    private final RequestValidator validator = new RequestValidator("12345");

    @Test
    public void validatesRepeatedFieldsWithoutMutatingValues() {
        List<String> values = Collections.unmodifiableList(Arrays.asList(
            "+1415xxxxxxx", "+1325xxxxxxx", "+1415xxxxxxx"));
        Map<String, List<String>> form = Collections.singletonMap("MessagingBinding.Address", values);

        Assert.assertTrue(validator.validateWithMultiValueParams(url, form, signature));
        Assert.assertEquals(Arrays.asList("+1415xxxxxxx", "+1325xxxxxxx", "+1415xxxxxxx"), values);
    }

    @Test
    public void sortsKeysAndUniqueValues() {
        Map<String, List<String>> form = new LinkedHashMap<>();
        form.put("Zebra", Collections.singletonList("last"));
        form.put("Alpha", Arrays.asList("2", "1", "2"));

        Assert.assertTrue(validator.validateWithMultiValueParams(url, form, "Ohrr7Sov8tIdnFM9PFOr60CCPuA="));
    }

    @Test
    public void rejectsMissingAndAlteredValues() {
        Assert.assertFalse(validator.validateWithMultiValueParams(url,
            Collections.singletonMap("MessagingBinding.Address", Collections.singletonList("+1325xxxxxxx")), signature));
        Assert.assertFalse(validator.validateWithMultiValueParams(url,
            Collections.singletonMap("MessagingBinding.Address", Arrays.asList("+1325xxxxxxx", "+1415yyyyyyy")), signature));
        Assert.assertFalse(validator.validateWithMultiValueParams(url,
            Collections.singletonMap("MessagingBinding.Address", Arrays.asList("+1325xxxxxxx", "+1415xxxxxxx")), null));
    }

    @Test
    public void preservesSingleValueCompatibility() {
        Map<String, List<String>> form = new HashMap<>();
        form.put("Digits", Collections.singletonList("1234"));
        form.put("CallSid", Collections.singletonList("CA1234567890ABCDE"));
        form.put("To", Collections.singletonList("+18005551212"));
        form.put("Caller", Collections.singletonList("+14158675309"));
        form.put("From", Collections.singletonList("+14158675309"));

        Assert.assertTrue(validator.validateWithMultiValueParams(url, form, "RSOYDt4T1cUTdK1PDd93/VVr8B8="));
    }

    @Test
    public void acceptsSignaturesWithAndWithoutPort() {
        Map<String, List<String>> form = Collections.singletonMap("MessagingBinding.Address",
            Arrays.asList("+1325xxxxxxx", "+1415xxxxxxx"));

        Assert.assertTrue(validator.validateWithMultiValueParams(url.replace(".com/", ".com:1234/"), form, signature));
        Assert.assertTrue(validator.validateWithMultiValueParams(url, form, "0xsOvgW2r/jA0tMVryCTuM9gv8U="));
    }

    @Test
    public void supportsConfiguredAlgorithmWithoutFallback() {
        Map<String, List<String>> form = Collections.singletonMap("MessagingBinding.Address",
            Arrays.asList("+1415xxxxxxx", "+1325xxxxxxx", "+1325xxxxxxx"));
        String sha256 = "LFsCKonySoJJ5LEuE1Yup2PBG8Qp2U1sV3DTwGuY/r4=";

        Assert.assertTrue(validator.validateWithMultiValueParams(url, form, sha256, RequestValidator.HMAC_SHA256));
        Assert.assertFalse(validator.validateWithMultiValueParams(url, form, sha256));
        Assert.assertFalse(validator.validateWithMultiValueParams(url, form, signature, "unsupported"));
        Assert.assertFalse(validator.validateWithMultiValueParams(url, form, signature, RequestValidator.HMAC_SHA256));
    }

    @Test
    public void acceptsNoValuesAndNormalizesNullElementsAsEmpty() {
        String urlOnly = "zYQTYrRWXE7LtzbG4PfP7/bkkGo=";
        Assert.assertTrue(validator.validateWithMultiValueParams(url, null, urlOnly));
        Assert.assertTrue(validator.validateWithMultiValueParams(url, Collections.emptyMap(), urlOnly));
        Map<String, List<String>> form = new HashMap<>();
        form.put("NoValues", Collections.emptyList());
        form.put("NullList", null);
        Assert.assertTrue(validator.validateWithMultiValueParams(url, form, urlOnly));
        form.put("Empty", Arrays.asList(null, "", null));
        Assert.assertTrue(validator.validateWithMultiValueParams(url, form, "+H+hXCEG8vLFrgCHQnaVi9St5Co="));
    }
}
