package edu.whu.demo.venue;

import edu.whu.minispring.MiniApplicationContext;
import edu.whu.minispring.ScopeType;

public final class VenueContainerSetup {

    private VenueContainerSetup() {
    }

    public static MiniApplicationContext open() {
        MiniApplicationContext ctx = new MiniApplicationContext();
        ctx.register("venueStore", VenueStore.class, ScopeType.SINGLETON);
        ctx.register("emailNotice", EmailNoticeSender.class, ScopeType.SINGLETON);
        ctx.register("campusNotice", CampusNoticeSender.class, ScopeType.SINGLETON);
        ctx.register("venueService", VenueService.class, ScopeType.SINGLETON);
        ctx.start();
        return ctx;
    }
}
