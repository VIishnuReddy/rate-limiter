package org.example.state;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FixedState {
      int count;

    public FixedState(int count, long windowStart) {
        this.count = count;
        this.windowStart = windowStart;
    }

    long windowStart;
}
