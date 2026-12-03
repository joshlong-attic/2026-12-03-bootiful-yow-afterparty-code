package com.example.demo.adoptions;

import org.springframework.modulith.events.Externalized;

@Externalized // ("messageChannelName")
public record  DogAdoptedEvent (int dogId) {
}
