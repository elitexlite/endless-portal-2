package net.codexarchonic.infinity.bookshelf;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;

/**
 * Finds the book that opened a portal to a generated dimension.
 *
 * <p>Whenever a book (or {@code /warp text}) opens a dimension, the mod appends
 * {@code generated_<id> -> text} to {@code <world>/datapacks/infinity/translation_tables.json}
 * (newlines are stored as {@code /n}). The bookshelf reads that file back.
 */
public final class DimensionBookLookup {
    private static final String TABLE = "translation_tables.json";

    private DimensionBookLookup() {}

    /** True for dimensions that belong to this mod (namespace {@code infinity}). */
    public static boolean isEndlessDimension(Identifier dimension) {
        return dimension.getNamespace().equals(ModBookshelf.MOD_ID);
    }

    /** The recorded origin book for a dimension, if the mod ever saw the text that created it. */
    public static Optional<ItemStack> originBook(MinecraftServer server, Identifier dimension) {
        return originText(server, dimension).map(text -> {
            String firstLine = text.isBlank() ? "Blank Book" : text.strip().split("\n", 2)[0];
            return BookGenerator.createSignedBook(firstLine, BookGenerator.AUTHOR, List.of(text));
        });
    }

    /**
     * Fallback for dimensions opened without a book (keys, {@code /warp id}, random portals):
     * a book that says where it is. It will not reopen the dimension because the original text is unknown.
     */
    public static ItemStack unknownOriginBook(Identifier dimension) {
        String id = dimension.getPath();
        String page = "This place has no known origin book.\n\nIt was opened without one: a key, a command, or pure chance.\n\nDimension: " + id;
        return BookGenerator.createSignedBook("Unwritten: " + id, BookGenerator.AUTHOR, List.of(page));
    }

    static Optional<String> originText(MinecraftServer server, Identifier dimension) {
        Path file = server.getWorldPath(LevelResource.DATAPACK_DIR).resolve(ModBookshelf.MOD_ID).resolve(TABLE);
        if (!Files.isRegularFile(file)) return Optional.empty();
        try (Reader reader = Files.newBufferedReader(file)) {
            JsonReader json = new JsonReader(reader);
            json.setLenient(true); // the mod writes JSON-like text, escaping only quotes
            JsonElement root = JsonParser.parseReader(json);
            if (!root.isJsonObject()) return Optional.empty();
            JsonObject table = root.getAsJsonObject();
            JsonElement entry = table.get(dimension.getPath());
            if (entry == null) return Optional.empty();
            String text;
            if (entry.isJsonArray()) {
                JsonArray array = entry.getAsJsonArray();
                if (array.isEmpty()) return Optional.empty();
                text = array.get(0).getAsString(); // several books can map to one id; use the first
            } else {
                text = entry.getAsString();
            }
            return Optional.of(text.replace("/n", "\n"));
        } catch (IOException | RuntimeException e) {
            return Optional.empty();
        }
    }
}
