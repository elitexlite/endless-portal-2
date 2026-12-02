package net.lerariemann.infinity.registry.var;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.lerariemann.infinity.util.Platform;
import net.lerariemann.infinity.util.InfinityMethods;
import net.lerariemann.infinity.util.teleport.WarpLogic;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.permissions.Permissions;
import java.util.Random;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class ModCommands {
    public static final DynamicCommandExceptionType MALFORM_IDENTIFIER_EXCEPTION = new DynamicCommandExceptionType(
            id -> Component.translatableEscape("error.infinity.warp.malformed_identifier", id)
    );
    public static final DynamicCommandExceptionType TIMEBOMBED_EXCEPTION = new DynamicCommandExceptionType(
            id -> Component.translatableEscape("error.infinity.warp.timebombed", id)
    );

    public static void registerCommands() {
        String warp;
        if (Platform.isModLoaded("ftbessentials") || Platform.isModLoaded("fabric-essentials")) // FTB/Fabric Essentials add their own warp command that plays havoc with ours.
            warp = "dimwarp";
        else {
            warp = "warp";
        }
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(literal(warp)
                .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                .then(
                        Commands.literal("random").executes((context -> {
                            final long text = InfinityMethods.getRandomSeed(new Random());
                            WarpLogic.requestWarpById(context, text);
                            return 1;
                        }))
                )
                .then(
                        Commands.literal("existing").then(
                                argument("existing", DimensionArgument.dimension()).executes(context -> {
                                    final ResourceLocation identifier = context.getArgument("existing", ResourceLocation.class);
                                    WarpLogic.requestWarpToExisting(context, identifier);
                                    return 1;
                                })
                        )
                )
                .then(
                        Commands.literal("id").then(
                                argument("id", IntegerArgumentType.integer())
                                        .executes(context -> {
                                            final int value = IntegerArgumentType.getInteger(context, "id");
                                            WarpLogic.requestWarpById(context, value);
                                            return 1;
                                        })
                        )
                )
                .then(
                        argument("text", StringArgumentType.string())
                                .executes(context -> {
                                    final String text = StringArgumentType.getString( context, "text");
                                    WarpLogic.requestWarpByText(context, text);
                                    return 1;
                                })
                )
        ));
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(literal("respawn")
                .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)).executes(context -> {
                    WarpLogic.respawnAlive(context.getSource().getPlayer());
                    return 1;
                })));
    }
}
