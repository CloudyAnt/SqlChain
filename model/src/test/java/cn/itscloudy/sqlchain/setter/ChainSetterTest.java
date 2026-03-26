package cn.itscloudy.sqlchain.setter;

import cn.itscloudy.sqlchain.CollectionUtil;
import cn.itscloudy.sqlchain.TestUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

class ChainSetterTest {

    @Test
    void shouldSupply() {
        List<FullInfo> fullInfos = Arrays
                .asList(new FullInfo(2), new FullInfo(1), new FullInfo(1), new FullInfo(0));

        List<ExtraInfo> extraInfos = Arrays.asList(new ExtraInfo(0, "L"), new ExtraInfo(1, "O"),
                new ExtraInfo(2, "C"));

        List<SetPreparation<Integer, ExtraInfo>> preps = CollectionUtil.list(fullInfos, i ->
                new SetPreparation<>(i.getExtraId(), extraInfo -> i.setExtraName(extraInfo.getName())));
        ChainSetter.supply(preps, ids -> extraInfos, ExtraInfo::getId);

        List<String> extraName = CollectionUtil.list(fullInfos, FullInfo::getExtraName);
        TestUtil.assertList(extraName, "C", "O", "O", "L");
    }

    @Setter
    @Getter
    static class FullInfo {

        private int extraId;

        private String extraName;

        public FullInfo(int extraId) {
            this.extraId = extraId;
        }
    }

    @Getter
    @AllArgsConstructor
    static class ExtraInfo {

        private int id;

        private String name;
    }
}
