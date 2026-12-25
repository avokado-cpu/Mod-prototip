package com.taha.tahamod;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;

/** /taha cooldown reset  -> jumpscare bekleme suresini sifirlar (op yetkisi gerekir). */
public final class TahaCommands {

    private TahaCommands() {}

    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("taha")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("cooldown")
                        .then(Commands.literal("reset")
                                .executes(ctx -> {
                                    JumpscareHandler.resetAllCooldowns();
                                    ClientSoundLock.reset();
                                    ctx.getSource().sendSuccess(
                                            () -> Component.literal("Taha: jumpscare cooldown sifirlandi."), true);
                                    return 1;
                                }))));
    }
}
