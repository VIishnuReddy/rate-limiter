package org.example.state;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TokenState {
    double tokens;
    long lastRefillTime;

    public TokenState(double tokens,long lastRefillTime) {
        this.lastRefillTime = lastRefillTime;
        this.tokens = tokens;
    }
}
