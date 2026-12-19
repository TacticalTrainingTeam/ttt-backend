package de.tacticalteam.backend.domain.model.squad;

import java.util.List;

import de.tacticalteam.backend.domain.model.user.User;
import lombok.With;

@With
public record SquadXml(String nick, String name, String email, String web, String picture, String title, List<User> members) {

    private static final String NICK = "TTT";
    private static final String NAME = "Tactical Training Team";
    private static final String EMAIL = "kontakt@tacticalteam.de";
    private static final String WEB = "tacticalteam.de";
    private static final String PICTURE = "logo.paa";
    private static final String PICTURE_SUBDUED = "logo_subdued.paa";
    private static final String TITLE = "Tactical Training Team";


    public static SquadXml ttt() {
        return new SquadXml(NICK, NAME, EMAIL, WEB, PICTURE, TITLE, List.of());
    }

    public static SquadXml tttSubdued() {
        return new SquadXml(NICK, NAME, EMAIL, WEB, PICTURE_SUBDUED, TITLE, List.of());
    }
}
