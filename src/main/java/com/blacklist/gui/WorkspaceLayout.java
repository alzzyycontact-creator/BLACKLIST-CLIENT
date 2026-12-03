/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

public record WorkspaceLayout(int left, int top, int width, int height, int contentX, int right, int bodyTop, int bottom, int inspectorX, boolean columns, int inspectorWidth, int catalogRight) {
    public static final int SIDEBAR_WIDTH = 124;
    public static final int SIDEBAR_GAP = 10;
    static final int WINDOW_MAX = 566;
    static final int WINDOW_MAX_NARROW = 476;
    static final int SETTINGS_WIDTH = 224;
    public static final int ROW_HEIGHT = 28;
    public static final int ROW_PITCH = 34;
    public static final int GRID_GAP = 8;

    public WorkspaceLayout(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9, boolean bl) {
        this(n, n2, n3, n4, n5, n6, n7, n8, n9, bl, 0, 0);
    }

    public WorkspaceLayout(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9, boolean bl, int n10) {
        this(n, n2, n3, n4, n5, n6, n7, n8, n9, bl, n10, 0);
    }

    public boolean detachedInspector() {
        return this.inspectorWidth > 0;
    }

    public boolean catalog() {
        return this.catalogRight > 0;
    }

    public int sidebarX() {
        return this.left - 10 - 124;
    }

    public int sidebarRight() {
        return this.left - 10;
    }

    public boolean containsSidebar(double d, double d2) {
        return d >= (double)this.sidebarX() && d < (double)this.sidebarRight() && d2 >= (double)this.top && d2 < (double)(this.top + this.height);
    }

    public boolean containsNavigation(double d, double d2) {
        return this.containsSidebar(d, d2) && d2 >= (double)this.navigationTop() && d2 < (double)this.navigationBottom();
    }

    public int logoY() {
        return this.top + 14;
    }

    public int moduleCardRight(double d) {
        return this.moduleListRight(d) - 10;
    }

    public int moduleScrollbarX(double d) {
        return this.moduleListRight(d) - 3;
    }

    public int presetLeft() {
        return this.left + 8;
    }

    public int presetWidth() {
        return Math.min(108, (this.right - this.presetLeft() - 80) / 2);
    }

    public int blacklistPresetLeft() {
        return this.presetLeft() + this.presetWidth() + 8;
    }

    public int navigationTop() {
        return this.top + 54;
    }

    public int navigationGap() {
        return 10;
    }

    public int accountY() {
        return this.top + this.height - 36;
    }

    public int accountSize() {
        return 24;
    }

    public int navigationBottom() {
        return this.accountY() - 12;
    }

    public int navigationPitch(int n) {
        if (n <= 0) {
            return 28;
        }
        return Math.clamp((long)((this.navigationBottom() - this.navigationTop() - this.navigationGap()) / n), 22, 28);
    }

    public int navigationScrollLimit(int n) {
        return Math.max(0, this.navigationPitch(n) * n + this.navigationGap() - (this.navigationBottom() - this.navigationTop()));
    }

    public int themeSwitchY() {
        return this.bottom + 6;
    }

    public int themeSwitchHeight() {
        return 20;
    }

    public int profileLeft() {
        return this.blacklistPresetLeft() + this.presetWidth() + 12;
    }

    public int profileWidth() {
        return Math.max(1, this.right - this.profileLeft() - 4);
    }

    public int profileY() {
        return this.bottom + 12;
    }

    public int helpLeft() {
        return this.left + 12;
    }

    public int helpWidth() {
        return Math.max(1, this.width - 24);
    }

    public int helpY() {
        return this.bottom + 31;
    }

    public int moduleListLeft(double d) {
        return this.contentX - (int)Math.round(12.0 * (1.0 - Math.clamp(d, 0.0, 1.0)));
    }

    public int moduleClipLeft() {
        return this.contentX - 6;
    }

    public int moduleListRight(double d) {
        if (this.catalog()) {
            return this.inspectorX - 10;
        }
        if (!this.columns || this.detachedInspector()) {
            return this.right;
        }
        int n = Math.min(72, (this.right - this.contentX) / 8);
        return this.inspectorX - 10 + (int)Math.round((double)n * (1.0 - Math.clamp(d, 0.0, 1.0)));
    }

    public WorkspaceLayout moduleInspector(double d) {
        if (this.catalog()) {
            int n = (int)Math.round(12.0 * (1.0 - Math.clamp(d, 0.0, 1.0)));
            return new WorkspaceLayout(this.left, this.top, this.width, this.height, this.contentX, this.catalogRight + n, this.top + 12, this.bottom, this.inspectorX + n, true);
        }
        if (this.detachedInspector()) {
            return new WorkspaceLayout(this.inspectorX, this.top, this.inspectorWidth, this.height, this.inspectorX, this.inspectorX + this.inspectorWidth, this.top + 12, this.top + this.height - 10, this.inspectorX, true);
        }
        if (!this.columns) {
            return new WorkspaceLayout(this.left, this.top, this.width, this.height, this.contentX, this.right, this.bodyTop, this.bottom, this.contentX, false);
        }
        int n = (int)Math.round(12.0 * (1.0 - Math.clamp(d, 0.0, 1.0)));
        return new WorkspaceLayout(this.left, this.top, this.width, this.height, this.columns ? this.contentX : this.contentX + n, this.right + n, this.bodyTop, this.bottom, this.inspectorX + n, this.columns);
    }

    public int moduleInspectorClipLeft(double d) {
        if (this.detachedInspector() || this.catalog()) {
            return this.inspectorX;
        }
        return this.columns ? Math.max(this.moduleListRight(d) + 10, this.moduleInspector(d).inspectorX()) : this.contentX;
    }

    public int moduleGridColumns() {
        return !this.catalog() && this.moduleCardRight(0.0) - this.contentX >= 340 ? 2 : 1;
    }

    public int moduleCardWidth() {
        return Math.max(1, (this.moduleCardRight(0.0) - this.contentX - (this.moduleGridColumns() - 1) * 8) / this.moduleGridColumns());
    }

    public int moduleCardX(int n, double d) {
        return this.moduleListLeft(d) + n % this.moduleGridColumns() * (this.moduleCardWidth() + 8);
    }

    public int moduleContentHeight(int n) {
        return (n + this.moduleGridColumns() - 1) / this.moduleGridColumns() * 34;
    }

    public boolean containsWorkspace(double d, double d2) {
        return d >= (double)this.contentX && d < (double)this.right && d2 >= (double)(this.top + 12) && d2 < (double)this.bottom;
    }

    public WorkspaceLayout offset(int n, int n2) {
        return new WorkspaceLayout(this.left + n, this.top + n2, this.width, this.height, this.contentX + n, this.right + n, this.bodyTop + n2, this.bottom + n2, this.inspectorX + n, this.columns, this.inspectorWidth, this.catalog() ? this.catalogRight + n : 0);
    }

    public static WorkspaceLayout calculateModules(int n, int n2, double d) {
        int n3 = 134;
        int n4 = 8;
        boolean bl = n >= 766;
        int n5 = bl ? Math.min(n3 + 566, n - 2 * n4 - 12 - 224) : Math.min(n3 + 476, n - 2 * n4);
        n5 = Math.max(n3 + 1, n5);
        int n6 = Math.max(1, Math.min(408, n2 - 16));
        int n7 = bl ? 224 : 0;
        int n8 = Math.max(n4, (n - n5) / 2);
        int n9 = Math.max(n4, (n - n5 - 12 - n7) / 2);
        double d2 = Math.clamp(d * 2.0, 0.0, 1.0);
        int n10 = bl ? n8 + (int)Math.round((double)(n9 - n8) * d2) : n8;
        int n11 = (n2 - n6) / 2;
        int n12 = n10 + n3;
        int n13 = n5 - n3;
        int n14 = n12 + 12;
        int n15 = n12 + n13 - 10;
        int n16 = bl ? n9 + n5 + 12 : n14;
        return new WorkspaceLayout(n12, n11, n13, n6, n14, n15, n11 + 50, n11 + n6 - 44, n16, bl, n7);
    }

    public static WorkspaceLayout calculateCatalog(int n, int n2, double d) {
        WorkspaceLayout workspaceLayout = WorkspaceLayout.calculateModules(n, n2, d);
        if (!workspaceLayout.detachedInspector()) {
            return workspaceLayout;
        }
        double d2 = Math.clamp(d, 0.0, 1.0);
        WorkspaceLayout workspaceLayout2 = WorkspaceLayout.calculateModules(n, n2, 1.0);
        int n3 = workspaceLayout2.inspectorX() + workspaceLayout2.inspectorWidth() - workspaceLayout2.left();
        int n4 = workspaceLayout.width() + (int)Math.round((double)(n3 - workspaceLayout.width()) * d2);
        int n5 = workspaceLayout.contentX() + workspaceLayout.moduleCardWidth() + 20;
        return new WorkspaceLayout(workspaceLayout.left(), workspaceLayout.top(), n4, workspaceLayout.height(), workspaceLayout.contentX(), workspaceLayout.left() + n4 - 10, workspaceLayout.bodyTop(), workspaceLayout.bottom(), n5, true, 0, workspaceLayout.left() + n3 - 10);
    }

    public static WorkspaceLayout calculate(int n, int n2) {
        return WorkspaceLayout.calculate(n, n2, 0.0);
    }

    public static WorkspaceLayout calculate(int n, int n2, double d) {
        WorkspaceLayout workspaceLayout = WorkspaceLayout.calculateModules(n, n2, d);
        return new WorkspaceLayout(workspaceLayout.left(), workspaceLayout.top(), workspaceLayout.width(), workspaceLayout.height(), workspaceLayout.contentX(), workspaceLayout.right(), workspaceLayout.bodyTop(), workspaceLayout.bottom(), workspaceLayout.contentX(), false);
    }
}

