/*
 * MIT License
 *
 * Copyright (c) 2021 TerraForged
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.terraforged.mod.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class VanillaGen {
    protected final Registry<StructureSet> structureSets;
    protected final NoiseBasedChunkGenerator vanillaGenerator;
    protected final Holder<NoiseGeneratorSettings> settings;
    protected final Registry<NormalNoise> parameters;

    protected int lavaLevel;
    protected Aquifer.FluidStatus fluidStatus1;
    protected Aquifer.FluidStatus fluidStatus2;
    protected volatile Aquifer.FluidPicker globalFluidPicker;

    public VanillaGen(BiomeSource biomeSource, VanillaGen other) {
        this(biomeSource, other.settings, other.parameters, other.structureSets);
    }

    public VanillaGen(BiomeSource biomeSource, Holder<NoiseGeneratorSettings> settings, Registry<NormalNoise> parameters, Registry<StructureSet> structures) {
        this.settings = settings;
        this.parameters = parameters;
        this.structureSets = structures;
        this.vanillaGenerator = new NoiseBasedChunkGenerator(biomeSource, settings);
    }

    public Holder<NoiseGeneratorSettings> getSettings() {
        return settings;
    }

    public Registry<StructureSet> getStructureSets() {
        return structureSets;
    }

    public Aquifer.FluidPicker getGlobalFluidPicker() {
        var picker = globalFluidPicker;
        if (picker == null) {
            synchronized (this) {
                picker = globalFluidPicker;
                if (picker == null) {
                    var value = settings.value();
                    int seaLevel = value.seaLevel();
                    this.lavaLevel = Math.min(-54, seaLevel);
                    this.fluidStatus1 = new Aquifer.FluidStatus(-54, Blocks.LAVA.defaultBlockState());
                    this.fluidStatus2 = new Aquifer.FluidStatus(seaLevel, value.defaultFluid());
                    picker = (x, y, z) -> y < lavaLevel ? fluidStatus1 : fluidStatus2;
                    this.globalFluidPicker = picker;
                }
            }
        }
        return picker;
    }
}
