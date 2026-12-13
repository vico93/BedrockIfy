package me.juancarloscp52.bedrockify.client.features.worldColorNoise;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.synth.NoiseStack;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;

public class WorldColorNoiseSampler {
    private final NoiseStack noiseSampler;

    public WorldColorNoiseSampler(){
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(98756L));
        SimplexNoise base = new SimplexNoise(random);
        // The former -1, 0, 1 octaves seed the high frequency from the base noise.
        long highSeed = (long) (base.get(0, 0, 0) * (double) Long.MAX_VALUE);
        noiseSampler = NoiseStack.builder()
                .add(new SimplexNoise(new WorldgenRandom(new LegacyRandomSource(highSeed))), 2.0, 1f / 7)
                .add(base, 1.0, 2f / 7)
                .add(new SimplexNoise(random), 0.5, 4f / 7)
                .build();
    }

    public double getSample (double x, double z, float scale){
        return noiseSampler.get(x/scale, z/scale);
    }

    public int applyNoise(BlockPos pos, int previousColor, float scale, float intensity){
        double noiseValue = this.getSample(pos.getX(),pos.getZ(),scale);
        double d1=noiseValue*2; // round noiseValue to nearest half number to reduce softness
        d1=Math.round(d1);
        noiseValue=d1/2;

        d1=this.getSample(pos.getX(),pos.getZ(),0.2f); // get noise value for per-block noise

        int noiseValueInt=blend(previousColor,(float)noiseValue*intensity); // combine noiseValue and per-block noise value
        return blend(noiseValueInt,(float)d1*(intensity*0.6f));
    }

    private float[] getAlphaColorArray(final int hex) {
        return new float[]{((hex >> 24) & 255) / 255f, ((hex >> 16) & 255) / 255f, ((hex >> 8) & 255) / 255f, ((hex) & 255) / 255f};
    }

    private int toIntColor(final float[] alphaColorArray) {
        return (((int) Math.floor(alphaColorArray[0] * 255) & 255) << 24) + (((int) Math.floor(alphaColorArray[1] * 255) & 255) << 16) + (((int) Math.floor(alphaColorArray[2] * 255) & 255) << 8) + ((int) Math.floor(alphaColorArray[3] * 255) & 255);
    }

    private int blend(final int color1, final float ratio) {
        final float[] rgb1 = getAlphaColorArray(color1);
        final float[] rgb2 = getAlphaColorArray(0);
        final float negative = 1-ratio;
        return toIntColor(new float[]{Math.clamp(rgb2[0] * ratio + rgb1[0] * negative,0,1), Math.clamp(rgb2[1] * ratio + rgb1[1] * negative,0,1), Math.clamp(rgb2[2] * ratio + rgb1[2] * negative,0,1), Math.clamp(rgb2[3] * ratio + rgb1[3] * negative,0,1)});
    }

}
