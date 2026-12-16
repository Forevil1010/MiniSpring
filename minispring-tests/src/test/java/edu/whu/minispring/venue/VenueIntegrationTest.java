package edu.whu.minispring.venue;

import edu.whu.demo.venue.CampusNoticeSender;
import edu.whu.demo.venue.EmailNoticeSender;
import edu.whu.demo.venue.VenueContainerSetup;
import edu.whu.demo.venue.VenueOperations;
import edu.whu.demo.venue.VenueStore;
import edu.whu.minispring.MiniApplicationContext;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VenueIntegrationTest {

    @Test
    void t14_v01_venueReserveThroughContainer() {
        try (MiniApplicationContext ctx = VenueContainerSetup.open()) {
            VenueOperations service = ctx.getBean(VenueOperations.class);

            assertTrue(Proxy.isProxyClass(service.getClass()), "venueService should be a JDK proxy");

            String receipt = service.reserve("A-801", "教学楼 201", "小林");

            assertEquals("场地已登记:A-801:教学楼 201", receipt);

            VenueStore store = (VenueStore) ctx.getBean("venueStore");
            assertEquals(1, store.getRegisteredCount());
            assertEquals("A-801:教学楼 201", store.records().get(0));

            EmailNoticeSender email = (EmailNoticeSender) ctx.getBean("emailNotice");
            assertEquals(1, email.getSendCount());
            assertEquals("小林", email.getLastRecipient());
            assertEquals("场地已登记:A-801:教学楼 201", email.getLastMessage());

            CampusNoticeSender campus = (CampusNoticeSender) ctx.getBean("campusNotice");
            assertEquals(0, campus.getSendCount(), "campusNotice should not be used");

            List<String> trace = ctx.lastMonitorTrace();
            assertEquals(
                    List.of("log-enter", "timer-start", "target", "timer-end", "log-exit"),
                    trace);
        }
    }

    @Test
    void v02_venueSingletonReturnsSameProxy() {
        try (MiniApplicationContext ctx = VenueContainerSetup.open()) {
            VenueOperations first = ctx.getBean(VenueOperations.class);
            VenueOperations second = ctx.getBean(VenueOperations.class);
            assertSame(first, second, "singleton venueService should return the same proxy");
        }
    }
}
