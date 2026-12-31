package net.vg.sagittary.client;

/** Added to the player render state (26.1+): arrows showing out of a worn quiver, -1 = no quiver. */
public interface QuiverBackState {
    int sagittary$quiverArrows();
    void sagittary$quiverArrows(int arrows);
}
