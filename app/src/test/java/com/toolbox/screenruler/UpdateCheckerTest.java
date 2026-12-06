package com.toolbox.screenruler;

import static org.junit.Assert.*;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class UpdateCheckerTest {
    @Test public void comparesNumericVersions() throws Exception {
        assertTrue(UpdateChecker.parseRelease("{\"tag_name\":\"v1.0.10\"}", "1.0.1").newer);
        assertFalse(UpdateChecker.parseRelease("{\"tag_name\":\"v1.0.1\"}", "1.0.1").newer);
        assertFalse(UpdateChecker.parseRelease("{\"tag_name\":\"v1.0.0\"}", "1.0.1").newer);
    }

    @Test public void ignoresDraftAndPrerelease() throws Exception {
        assertNull(UpdateChecker.parseRelease("{\"draft\":true}", "1.0.1"));
        assertNull(UpdateChecker.parseRelease("{\"prerelease\":true}", "1.0.1"));
    }

    @Test public void usesProjectUrlInsteadOfResponseLink() throws Exception {
        assertEquals(UpdateChecker.PROJECT_URL + "/releases/tag/v1.1.0",
                UpdateChecker.parseRelease("{\"tag_name\":\"v1.1.0\",\"html_url\":\"https://example.com\"}", "1.0.1").releaseUrl);
    }

    @Test public void rejectsMalformedResponses() {
        for (String body : new String[]{"not json", "[]", "{}", "{\"tag_name\":\"v1.1.0-beta\"}",
                "{\"tag_name\":\"v999999999999.0.0\"}"}) {
            assertThrows(Exception.class, () -> UpdateChecker.parseRelease(body, "1.0.1"));
        }
    }
}
