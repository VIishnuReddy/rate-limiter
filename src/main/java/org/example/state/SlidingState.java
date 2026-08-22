package org.example.state;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayDeque;
import java.util.Deque;

@Getter
@Setter
public class SlidingState {

   private Deque<Long> timestamps;

   public SlidingState(){
      this.timestamps=new ArrayDeque<>();
   }
}
