package de.example.portal;

import dev.meak.boot.test.MeakTest;
import dev.meak.context.IntegrationTestContext;
import dev.meak.distributed.MeakDistributedConfig;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

@MeakTest({HomePage.class, DemoUsers.class, HomePageTest.LocalOnly.class})
class HomePageTest {
    static class LocalOnly implements MeakDistributedConfig {
        @Override public List<String> getHosts() { return List.of(); }
    }

    @Test
    void guestIsSentToLogin(IntegrationTestContext context) {
        var page = context.openPage("/index.html");
        assertTrue(page.getWindow().location.href.contains("/login.html"));
    }
}
