package com.stocktrading.model;

import javafx.beans.property.*;
import java.time.LocalDateTime;

/**
 * Represents a tradeable stock.
 * Uses JavaFX properties so that TableView cells update automatically
 * when the market simulator changes prices.
 */
public class Stock {

    // ── JavaFX properties (for live TableView binding) ───────────────────────
    private final IntegerProperty    id            = new SimpleIntegerProperty();
    private final StringProperty     symbol        = new SimpleStringProperty();
    private final StringProperty     companyName   = new SimpleStringProperty();
    private final DoubleProperty     currentPrice  = new SimpleDoubleProperty();
    private final DoubleProperty     openPrice     = new SimpleDoubleProperty();
    private final DoubleProperty     highPrice     = new SimpleDoubleProperty();
    private final DoubleProperty     lowPrice      = new SimpleDoubleProperty();
    private final LongProperty       volume        = new SimpleLongProperty();
    private final DoubleProperty     dailyChange   = new SimpleDoubleProperty();   // %
    private final DoubleProperty     prevClose     = new SimpleDoubleProperty();
    private final StringProperty     sector        = new SimpleStringProperty();
    private final DoubleProperty     marketCap     = new SimpleDoubleProperty();
    private final BooleanProperty    active        = new SimpleBooleanProperty(true);
    private       LocalDateTime      lastUpdated;

    // ── Constructors ─────────────────────────────────────────────────────────

    public Stock() {}

    public Stock(int id, String symbol, String companyName,
                 double currentPrice, double openPrice,
                 double dailyChange, long volume, String sector) {
        setId(id);
        setSymbol(symbol);
        setCompanyName(companyName);
        setCurrentPrice(currentPrice);
        setOpenPrice(openPrice);
        setDailyChange(dailyChange);
        setVolume(volume);
        setSector(sector);
        setPrevClose(openPrice);
        setHighPrice(currentPrice);
        setLowPrice(currentPrice);
    }

    // ── Business methods ─────────────────────────────────────────────────────

    /** Apply a new market price and update derived fields. */
    public void applyNewPrice(double newPrice) {
        if (newPrice <= 0) return;
        double prev = getCurrentPrice();
        setCurrentPrice(newPrice);
        if (newPrice > getHighPrice()) setHighPrice(newPrice);
        if (newPrice < getLowPrice())  setLowPrice(newPrice);
        double change = ((newPrice - getOpenPrice()) / getOpenPrice()) * 100.0;
        setDailyChange(change);
    }

    public boolean isGainer() { return dailyChange.get() > 0; }
    public boolean isLoser()  { return dailyChange.get() < 0; }

    // ── Property accessors ───────────────────────────────────────────────────

    public IntegerProperty  idProperty()           { return id; }
    public StringProperty   symbolProperty()       { return symbol; }
    public StringProperty   companyNameProperty()  { return companyName; }
    public DoubleProperty   currentPriceProperty() { return currentPrice; }
    public DoubleProperty   openPriceProperty()    { return openPrice; }
    public DoubleProperty   highPriceProperty()    { return highPrice; }
    public DoubleProperty   lowPriceProperty()     { return lowPrice; }
    public LongProperty     volumeProperty()       { return volume; }
    public DoubleProperty   dailyChangeProperty()  { return dailyChange; }
    public DoubleProperty   prevCloseProperty()    { return prevClose; }
    public StringProperty   sectorProperty()       { return sector; }
    public DoubleProperty   marketCapProperty()    { return marketCap; }
    public BooleanProperty  activeProperty()       { return active; }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int    getId()              { return id.get(); }
    public void   setId(int v)         { id.set(v); }

    public String getSymbol()          { return symbol.get(); }
    public void   setSymbol(String v)  { symbol.set(v); }

    public String getCompanyName()              { return companyName.get(); }
    public void   setCompanyName(String v)      { companyName.set(v); }

    public double getCurrentPrice()             { return currentPrice.get(); }
    public void   setCurrentPrice(double v)     { currentPrice.set(v); }

    public double getOpenPrice()                { return openPrice.get(); }
    public void   setOpenPrice(double v)        { openPrice.set(v); }

    public double getHighPrice()                { return highPrice.get(); }
    public void   setHighPrice(double v)        { highPrice.set(v); }

    public double getLowPrice()                 { return lowPrice.get(); }
    public void   setLowPrice(double v)         { lowPrice.set(v); }

    public long   getVolume()                   { return volume.get(); }
    public void   setVolume(long v)             { volume.set(v); }

    public double getDailyChange()              { return dailyChange.get(); }
    public void   setDailyChange(double v)      { dailyChange.set(v); }

    public double getPrevClose()                { return prevClose.get(); }
    public void   setPrevClose(double v)        { prevClose.set(v); }

    public String getSector()                   { return sector.get(); }
    public void   setSector(String v)           { sector.set(v); }

    public double getMarketCap()                { return marketCap.get(); }
    public void   setMarketCap(double v)        { marketCap.set(v); }

    public boolean isActive()                   { return active.get(); }
    public void    setActive(boolean v)         { active.set(v); }

    public LocalDateTime getLastUpdated()               { return lastUpdated; }
    public void          setLastUpdated(LocalDateTime v){ this.lastUpdated = v; }

    @Override
    public String toString() {
        return symbol.get() + " (" + companyName.get() + ") $" + currentPrice.get();
    }
}
