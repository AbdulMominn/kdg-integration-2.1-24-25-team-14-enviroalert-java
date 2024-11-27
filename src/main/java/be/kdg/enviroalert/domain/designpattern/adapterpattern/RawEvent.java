package be.kdg.enviroalert.domain.designpattern.adapterpattern;

import org.springframework.stereotype.Component;

import java.util.List;

public class RawEvent {
        private String type;
        private List<Integer> numericData;

        public RawEvent(String type, List<Integer> numericData) {
            this.type = type;
            this.numericData = numericData;
        }

        public String getType() {
            return type;
        }

        public List<Integer> getNumericData() {
            return numericData;
        }
}
