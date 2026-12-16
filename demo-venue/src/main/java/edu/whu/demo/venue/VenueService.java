package edu.whu.demo.venue;

import edu.whu.minispring.annotation.Monitored;
import edu.whu.minispring.annotation.Qualifier;

public final class VenueService implements VenueOperations {
    private final VenueStore store;
    private final NoticeSender notice;

    public VenueService(VenueStore store, @Qualifier("emailNotice") NoticeSender notice) {
        this.store = store;
        this.notice = notice;
    }

    @Override
    @Monitored
    public String reserve(String activityId, String room, String leader) {
        store.add(activityId + ":" + room);
        String receipt = "场地已登记:" + activityId + ":" + room;
        notice.send(leader, receipt);
        return receipt;
    }

    @Override
    public int getRegisteredCount() {
        return store.getRegisteredCount();
    }
}
