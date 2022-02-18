package com.solexgames.friends.model;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * @author GrowlyX
 * @since 6/22/2021
 */

@Getter
public class FriendController {

    private final Map<String, Friend> friendMap = new HashMap<>();

}
