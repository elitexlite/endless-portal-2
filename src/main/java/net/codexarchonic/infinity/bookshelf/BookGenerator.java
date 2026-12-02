package net.codexarchonic.infinity.bookshelf;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WrittenBookContent;

/**
 * Generates random, named, signed books.
 *
 * <p>Page one is a short phrase plus a random tag. Because the mod turns page one into a
 * dimension id by hashing it, every generated book opens its own dimension.
 */
public final class BookGenerator {
    public static final String AUTHOR = "The Infinity Bookshelf";
    /** Vanilla limit for written book titles. */
    public static final int MAX_TITLE_LENGTH = 32;

    private static final String[] ADJECTIVES = {
            "velvet", "hollow", "gilded", "silent", "restless", "amber", "crystal", "forgotten", "endless",
            "luminous", "wandering", "brittle", "crimson", "ivory", "midnight", "verdant", "sunken", "ancient",
            "electric", "whispering", "paper", "starlit", "scarlet", "frozen", "shattered", "drifting", "radiant",
            "inverted", "mossy", "obsidian", "copper", "twilight", "hidden", "burning", "pale", "tangled"
    };
    private static final String[] NOUNS = {
            "atlas", "orchard", "lantern", "cathedral", "archive", "harbor", "labyrinth", "garden", "compass",
            "library", "meadow", "citadel", "observatory", "river", "staircase", "mirror", "kingdom", "tide",
            "engine", "bridge", "chorus", "monolith", "market", "island", "clock", "forest", "lighthouse",
            "orbit", "gate", "reef", "tower", "canyon", "cinder", "horizon"
    };
    private static final String[] ABSTRACTS = {
            "echoes", "memory", "thunder", "forgetting", "daybreak", "static", "wonder", "salt", "glass",
            "embers", "silence", "rain", "second chances", "moths", "lightning", "small hours", "tomorrow",
            "sand", "dreams", "gravity", "snow", "arrivals", "mirrors", "strangers", "weather", "origins"
    };
    private static final String[] VERBS = {
            "drifts", "waits", "remembers", "unravels", "glows", "listens", "blooms", "collapses", "returns",
            "sings", "folds", "burns", "dissolves", "answers"
    };
    private static final String ALPHABET = "abcdefghjkmnpqrstuvwxyz23456789";

    private BookGenerator() {}

    /** Plain data for a generated book. */
    public record GeneratedBook(String title, List<String> pages) {}

    public static GeneratedBook generate(RandomSource random) {
        String phrase = switch (random.nextInt(3)) {
            case 0 -> pick(random, ADJECTIVES) + " " + pick(random, NOUNS) + " of " + pick(random, ABSTRACTS);
            case 1 -> "the " + pick(random, NOUNS) + " that " + pick(random, VERBS);
            default -> pick(random, ADJECTIVES) + " " + pick(random, ADJECTIVES) + " " + pick(random, NOUNS);
        };

        StringBuilder tag = new StringBuilder();
        for (int i = 0; i < 4; i++) tag.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));

        List<String> pages = new ArrayList<>();
        // Page one seeds the dimension, so keep it short and unique.
        pages.add(phrase + " " + tag);
        int extra = 2 + random.nextInt(3);
        for (int i = 0; i < extra; i++) pages.add(lorePage(random));

        return new GeneratedBook(titleCase(phrase), pages);
    }

    public static ItemStack createSignedBook(GeneratedBook book) {
        return createSignedBook(book.title(), AUTHOR, book.pages());
    }

    /** Builds a signed (written) book with the given title, author and plain-text pages. */
    public static ItemStack createSignedBook(String title, String author, List<String> pages) {
        List<Filterable<Component>> components = new ArrayList<>(pages.size());
        for (String page : pages) components.add(Filterable.passThrough(Component.literal(page)));

        ItemStack stack = new ItemStack(Items.WRITTEN_BOOK);
        stack.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(
                Filterable.passThrough(truncate(title)), author, 0, components, true));
        return stack;
    }

    public static String truncate(String title) {
        if (title.length() <= MAX_TITLE_LENGTH) return title;
        return title.substring(0, MAX_TITLE_LENGTH - 1).stripTrailing() + "\u2026";
    }

    private static String lorePage(RandomSource random) {
        StringBuilder sb = new StringBuilder();
        int sentences = 3 + random.nextInt(2);
        for (int i = 0; i < sentences; i++) {
            String s = switch (random.nextInt(4)) {
                case 0 -> "The " + pick(random, ADJECTIVES) + " " + pick(random, NOUNS) + " " + pick(random, VERBS) + " beyond the " + pick(random, NOUNS) + ".";
                case 1 -> "Nobody agrees on where the " + pick(random, NOUNS) + " of " + pick(random, ABSTRACTS) + " begins.";
                case 2 -> "Below the " + pick(random, ADJECTIVES) + " sky, " + pick(random, ABSTRACTS) + " " + pick(random, VERBS) + ".";
                default -> "I found a " + pick(random, ADJECTIVES) + " " + pick(random, NOUNS) + " made of " + pick(random, ABSTRACTS) + ".";
            };
            if (i > 0) sb.append(' ');
            sb.append(s);
        }
        return sb.toString();
    }

    private static String titleCase(String phrase) {
        StringBuilder out = new StringBuilder();
        for (String word : phrase.split(" ")) {
            if (word.isEmpty()) continue;
            boolean small = word.equals("of") || word.equals("the") || word.equals("that");
            if (out.length() > 0) out.append(' ');
            out.append(small && out.length() > 0 ? word : Character.toUpperCase(word.charAt(0)) + word.substring(1));
        }
        return truncate(out.toString());
    }

    private static String pick(RandomSource random, String[] words) {
        return words[random.nextInt(words.length)];
    }
}
