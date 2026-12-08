/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.block.BlockState
 *  net.minecraft.state.StateManager
 *  net.minecraft.state.property.Property
 *  net.minecraft.util.Identifier
 *  net.minecraft.registry.Registries
 */
package com.blacklist.bot;

import com.blacklist.bot.Schematic;
import java.util.Map;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

public final class SchematicStates {
    private SchematicStates() {
    }

    public static BlockState parse(String string) {
        Identifier identifier = Identifier.tryParse((String)Schematic.blockName(string));
        if (identifier == null) {
            return null;
        }
        Optional optional = Registries.BLOCK.getOptionalValue(identifier);
        if (optional.isEmpty()) {
            return null;
        }
        BlockState blockState = ((Block)optional.get()).getDefaultState();
        StateManager stateManager = ((Block)optional.get()).getStateManager();
        for (Map.Entry<String, String> entry : Schematic.properties(string).entrySet()) {
            Property property = stateManager.getProperty(entry.getKey());
            if (property == null) continue;
            blockState = SchematicStates.A(blockState, property, entry.getValue());
        }
        return blockState;
    }

    private static <T extends Comparable<T>> BlockState A(BlockState blockState, Property<T> property, String string) {
        return property.parse(string).map(comparable -> (BlockState)blockState.with(property, comparable)).orElse(blockState);
    }
}

