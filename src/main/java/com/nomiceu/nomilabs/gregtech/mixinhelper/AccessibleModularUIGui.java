package com.nomiceu.nomilabs.gregtech.mixinhelper;

import java.awt.*;
import java.util.Collection;

public interface AccessibleModularUIGui {

    void labs$removeExtraArea(String id);

    void labs$addExtraArea(String id, Rectangle area);

    Collection<Rectangle> labs$getExtraAreas();
}
