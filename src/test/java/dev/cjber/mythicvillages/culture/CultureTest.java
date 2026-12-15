package dev.cjber.mythicvillages.culture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CultureTest {
  @Test
  void everyCultureHasUniqueContentIds() {
    assertEquals(4, Culture.values().length);
    Set<String> ids = new HashSet<>();
    Set<String> content = new HashSet<>();
    for (Culture culture : Culture.values()) {
      assertTrue(ids.add(culture.id()), "duplicate culture id " + culture.id());
      for (String id :
          new String[] {
            culture.currencyItem(),
            culture.weaponItem(),
            culture.trophyItem(),
            culture.creatureId(),
            culture.stallId(),
            culture.villageStructureId()
          }) {
        assertTrue(content.add(id), "duplicate content id " + id);
        assertTrue(id.matches("[a-z0-9_]+"), "id should be a plain resource path: " + id);
      }
      assertTrue(!culture.displayName().isBlank(), "culture needs a display name");
    }
  }
}
