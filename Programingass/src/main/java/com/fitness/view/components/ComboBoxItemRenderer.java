package com.fitness.view.components;

import com.fitness.model.MembershipTier;
import com.fitness.model.PackageType;

import javax.swing.*;
import java.awt.*;

/**
 * Custom ListCellRenderer for JComboBox items (PackageType and MembershipTier)
 * Fitness Membership & Attendance System
 */
public class ComboBoxItemRenderer extends DefaultListCellRenderer {

    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                  boolean isSelected, boolean cellHasFocus) {
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

        if (value instanceof PackageType) {
            PackageType pt = (PackageType) value;
            setText(pt.getTypeName() + " ($" + String.format("%.2f", pt.getDefaultPrice()) + " / " + pt.getDefaultDuration() + " mo)");
        } else if (value instanceof MembershipTier) {
            MembershipTier mt = (MembershipTier) value;
            setText(mt.getTierName() + " (" + String.format("%.0f", mt.getDiscountPercent()) + "% Discount)");
        } else if (value == null) {
            setText("-- Select --");
        }

        setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        return this;
    }
}
