package dev.rinchan.paperplane;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PaperPlaneConfigTest {
    @TempDir Path directory;

    @Test void createsACommentedTomlWithAllFeaturesEnabled() throws Exception {
        assertEquals(new PaperPlaneConfig(true, true, true, true), PaperPlaneConfig.load(directory));
        Path file = directory.resolve("paper_plane.toml");
        assertTrue(Files.isRegularFile(file));
        String content = Files.readString(file);
        assertTrue(content.contains("# Paper Plane configuration"));
        assertTrue(content.contains("enableTpa = true"));
        assertTrue(content.contains("enableBack = true"));
        assertTrue(content.contains("enableChestLoot = true"));
        assertTrue(content.contains("enableRecipes = true"));
        assertEquals(new PaperPlaneConfig(true, true, true, true), PaperPlaneConfig.load(directory));
    }

    @Test void independentFeatureChoicesSurviveReloadAndMissingDefaults() throws Exception {
        Files.writeString(directory.resolve("paper_plane.toml"), "enableTpa = false\n");
        assertEquals(new PaperPlaneConfig(false, true, true, true), PaperPlaneConfig.load(directory));
        String migrated = Files.readString(directory.resolve("paper_plane.toml"));
        assertTrue(migrated.contains("enableChestLoot = true"));
        assertTrue(migrated.contains("enableRecipes = true"));

        Files.writeString(
            directory.resolve("paper_plane.toml"),
            "enableTpa = true\nenableBack = false\nenableChestLoot = false\nenableRecipes = false\n"
        );
        assertEquals(new PaperPlaneConfig(true, false, false, false), PaperPlaneConfig.load(directory));
        assertEquals(new PaperPlaneConfig(true, false, false, false), PaperPlaneConfig.load(directory));
    }

    @Test void rejectsWrongTypesInsteadOfSilentlyEnablingDisabledFeatures() throws Exception {
        Files.writeString(directory.resolve("paper_plane.toml"), "enableTpa = \"false\"\n");
        assertThrows(IllegalArgumentException.class, () -> PaperPlaneConfig.load(directory));
        Files.writeString(directory.resolve("paper_plane.toml"), "enableChestLoot = 1\n");
        assertThrows(IllegalArgumentException.class, () -> PaperPlaneConfig.load(directory));
        Files.writeString(directory.resolve("paper_plane.toml"), "enableRecipes = yes\n");
        assertThrows(IllegalArgumentException.class, () -> PaperPlaneConfig.load(directory));
    }

    @Test void holderHotReloadsDiskEditsAndAppliesScreenSavesImmediately() throws Exception {
        PaperPlaneConfig.Holder holder = new PaperPlaneConfig.Holder();
        assertEquals(new PaperPlaneConfig(true, true, true, true), holder.configure(directory));

        Path file = directory.resolve("paper_plane.toml");
        Files.writeString(
            file,
            "enableTpa = false\nenableBack = true\nenableChestLoot = false\nenableRecipes = false\n"
        );
        Files.setLastModifiedTime(file, FileTime.from(Instant.now().plusSeconds(5)));

        assertEquals(new PaperPlaneConfig(false, true, false, false), holder.get());

        holder.saveAndApply(new PaperPlaneConfig(true, false, true, false));
        assertEquals(new PaperPlaneConfig(true, false, true, false), holder.get());
        assertEquals(new PaperPlaneConfig(true, false, true, false), PaperPlaneConfig.load(directory));
    }
}
