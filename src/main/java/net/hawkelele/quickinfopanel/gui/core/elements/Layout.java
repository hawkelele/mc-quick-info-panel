package net.hawkelele.quickinfopanel.gui.core.elements;

import net.hawkelele.quickinfopanel.gui.core.properties.Alignment;
import net.hawkelele.quickinfopanel.gui.core.properties.Direction;
import net.hawkelele.quickinfopanel.gui.core.properties.Justifying;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Layout extends Element {
    protected final List<Element> children = new ArrayList<>();

    protected Direction direction = Direction.HORIZONTAL;
    protected Justifying justifying = Justifying.START;
    protected Alignment alignment = Alignment.START;
    protected Alignment contentAlignment = Alignment.START;

    protected int startingX, startingY;

    protected int preferredWidth = -1;
    protected int preferredHeight = -1;

    protected int gap = 0;
    protected boolean reverse = false;

    private List<Element> visibleChildren() {
        return children.stream().filter(e -> !e.shouldBeHidden()).toList();
    }

    public Layout direction(Direction direction) {
        this.direction = direction;
        return this;
    }

    public Layout gap(int gap) {
        this.gap = gap;
        return this;
    }

    public Layout justify(Justifying justifying) {
        this.justifying = justifying;
        return this;
    }

    public Layout align(Alignment alignment) {
        this.alignment = alignment;
        return this;
    }

    public Layout size(int width, int height) {
        this.preferredWidth = width;
        this.preferredHeight = height;
        return this;
    }

    public Layout child(Element child) {
        this.children.add(child);
        return this;
    }

    public Layout children(Element... elements) {
        this.children.addAll(Arrays.asList(elements));
        return this;
    }

    @Override
    public int getWidth() {
        return !shouldBeHidden() ? Math.max(getContentWidth(), preferredWidth) : 0;
    }

    @Override
    public int getHeight() {
        return !shouldBeHidden() ? Math.max(getContentHeight(), preferredHeight) : 0;
    }

    private int getContentWidth() {
        List<Element> visibleChildren = visibleChildren();
        if (direction == Direction.HORIZONTAL) {
            return visibleChildren.stream().mapToInt(Element::getWidth).sum() + (gap * Math.max(visibleChildren.size() - 1, 0));
        }
        return visibleChildren.stream().mapToInt(Element::getWidth).max().orElse(0);
    }


    private int getContentHeight() {
        List<Element> visibleChildren = visibleChildren();
        if (direction == Direction.HORIZONTAL) {
            return visibleChildren.stream().mapToInt(Element::getHeight).max().orElse(0);
        }
        return visibleChildren.stream().mapToInt(Element::getHeight).sum() + (gap * Math.max(visibleChildren.size() - 1, 0));
    }

    public Layout reverse() {
        this.reverse = true;
        return this;
    }

    @Override
    public void render(int x, int y) {
        if (this.hidden || this.shouldBeHidden()) return;

        int currentX = x, currentY = y;
        int currentGap = gap;

        if (direction == Direction.HORIZONTAL) {
            if (justifying == Justifying.END) currentX = getWidth() - getContentWidth();
            if (justifying == Justifying.CENTER) currentX = (getWidth() / 2) - (getContentWidth() / 2);
            if (justifying == Justifying.SPACE_BETWEEN) {
                List<Element> visibleChildren = visibleChildren();
                int blankSpace = getWidth() - visibleChildren.stream().mapToInt(Element::getWidth).sum();

                if (visibleChildren.size() == 1) {
                    // Nothing to space out against, so a lone child sits in the middle
                    currentX = x + blankSpace / 2;
                } else if (blankSpace > currentGap) {
                    currentGap = visibleChildren.size() > 1 ? blankSpace / (visibleChildren.size() - 1) : currentGap;
                }
            }

        } else {
            if (justifying == Justifying.END) currentY = getHeight() - getContentHeight();
            if (justifying == Justifying.CENTER) currentY = (getHeight() / 2) - (getContentHeight() / 2);
            if (alignment == Alignment.CENTER) currentX = (getWidth() / 2) - (getContentWidth() / 2);
            if (justifying == Justifying.SPACE_BETWEEN) {
                List<Element> visibleChildren = visibleChildren();
                int blankSpace = getHeight() - visibleChildren.stream().mapToInt(Element::getHeight).sum();

                if (visibleChildren.size() == 1) {
                    currentY = y + blankSpace / 2;
                } else if (blankSpace > currentGap) {
                    currentGap = visibleChildren.size() > 1 ? blankSpace / (visibleChildren.size() - 1) : currentGap;
                }
            }
        }

        boolean first = true;
        for (Element child : visibleChildren()) {
            if (alignment == Alignment.CENTER) {
                currentX = (getWidth() / 2) - (child.getWidth() / 2);
            }

            // Reversed children stack before the previous one, so they move back by their own size
            if (reverse && !first) {
                if (direction == Direction.HORIZONTAL) {
                    currentX -= child.getWidth() + currentGap;
                } else {
                    currentY -= child.getHeight() + currentGap;
                }
            }

            child.render(currentX, currentY);
            first = false;

            if (!reverse) {
                if (direction == Direction.HORIZONTAL) {
                    currentX += child.getWidth() + currentGap;
                } else {
                    currentY += child.getHeight() + currentGap;
                }
            }
        }

        renderDebugBounds(x, y, 0xFFFF4444);
    }

    public void render() {
        this.render(0, 0);
    }
}
