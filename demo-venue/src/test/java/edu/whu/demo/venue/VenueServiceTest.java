package edu.whu.demo.venue;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class VenueServiceTest {

    @Test
    void t14_venueReserveRecordsAndNotifies() {
        VenueStore store = new VenueStore();
        EmailNoticeSender email = new EmailNoticeSender();
        VenueService service = new VenueService(store, email);

        String receipt = service.reserve("A-801", "教学楼 201", "小林");

        assertEquals("场地已登记:A-801:教学楼 201", receipt);
        assertEquals(1, store.getRegisteredCount());
        assertEquals("A-801:教学楼 201", store.records().get(0));
        assertEquals(1, email.getSendCount());
        assertEquals("小林", email.getLastRecipient());
        assertEquals("场地已登记:A-801:教学楼 201", email.getLastMessage());
    }

    @Test
    void v01_venueSecondReserveIncrementsCount() {
        VenueStore store = new VenueStore();
        EmailNoticeSender email = new EmailNoticeSender();
        VenueService service = new VenueService(store, email);

        service.reserve("A-801", "教学楼 201", "小林");
        service.reserve("A-802", "教学楼 305", "小陈");

        assertEquals(2, store.getRegisteredCount());
        assertEquals(2, email.getSendCount());
    }
}
