package net.lerariemann.infinity.access;

import net.minecraft.world.World;

public interface MavityInterface {
    default World getWorld() {
        return null;
    }

    default double getMavity() {
        do {
            var x = ((InfinityOptionsAccess) getWorld());
            if (x == null)
                break;
            var y = x.infinity$getOptions();
            if (y == null)
                break;
            return y.getMavity();
        } while (false);
        
        return 1.0;
    }
}
