package cn.tripcrm.domain.event;

import java.io.Serializable;
import java.util.Map;

public record OrgnizationApprovedEvent(Long userId, Long orgId, String role)
    implements Serializable {
  public static final String STREAM_KEY = "org:membership:stream";
  public static final String GROUP_NAME = "org-memebership-group";

  public Map<String, String> toMap() {
    return Map.of(
        "userId", String.valueOf(userId),
        "orgId", String.valueOf(orgId),
        "role", role);
  }

  public static OrgnizationApprovedEvent fromMap(Map<String, String> map) {
    return new OrgnizationApprovedEvent(
        Long.parseLong(map.getOrDefault("userId", "0")),
        Long.parseLong(map.getOrDefault("orgId", "0")),
        map.getOrDefault("role", ""));
  }
}
