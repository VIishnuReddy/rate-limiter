package org.example;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRequest {
    private int count;
    private long windowStart;

    public UserRequest(int count, long windowStart) {
        this.count = count;
        this.windowStart = windowStart;
    }
}
