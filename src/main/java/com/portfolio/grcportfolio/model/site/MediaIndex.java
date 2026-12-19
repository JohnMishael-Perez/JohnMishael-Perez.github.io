package com.portfolio.grcportfolio.model.site;

import java.util.ArrayList;
import java.util.List;

/** Root object of data/site-assets/media.json. */
public class MediaIndex {

    private List<MediaItem> items = new ArrayList<>();

    public List<MediaItem> getItems() { return items; }
    public void setItems(List<MediaItem> items) { this.items = items; }
}
