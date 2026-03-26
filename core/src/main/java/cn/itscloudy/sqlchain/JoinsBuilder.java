package cn.itscloudy.sqlchain;

import java.util.List;

public interface JoinsBuilder<J extends JoinsBuilder<J>> {

    String getTableRef();

    List<Joiner<J>> getJoiners();

    default void addJoiner(Joiner<J> joiner) {
        getJoiners().add(joiner);
    }

    default void appendJoiners(StringBuilder sb) {
        List<Joiner<J>> joiners = getJoiners();
        if (joiners != null && !joiners.isEmpty()) {
            for (Joiner<?> joiner : joiners) {
                joiner.appendTo(sb);
            }
        }
    }
}
