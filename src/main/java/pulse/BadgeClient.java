package pulse;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import java.util.*;

public class BadgeClient {
    private static final Set<UUID> users = new HashSet<>();
    private static boolean sent;

    // свой шрифт: серверные ресурспаки не могут подменить значок своей картинкой
    private static final Style ICON = Style.EMPTY
            .withFont(new StyleSpriteSource.Font(Identifier.of("healvisuals", "badge")))
            .withColor(Formatting.WHITE);

    /** Имя + значок «+» справа. */
    public static MutableText withBadge(Text name) {
        return name.copy().append(Text.literal(" ")).append(Text.literal("\uE000").setStyle(ICON));
    }

    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(Badge.Users.ID, (payload, context) -> {
            users.clear();
            users.addAll(payload.list());
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> { users.clear(); sent = false; });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (!sent && mc.player != null && ClientPlayNetworking.canSend(Badge.Hello.ID)) {
                ClientPlayNetworking.send(new Badge.Hello());
                sent = true;
            }
        });
    }
    public static boolean has(UUID id) {
        var p = MinecraftClient.getInstance().player;
        return users.contains(id) || p != null && p.getUuid().equals(id);
    }
}
