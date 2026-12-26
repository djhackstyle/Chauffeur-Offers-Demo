package com.executivetransit.offersdemo;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Locale;


public class MainActivity extends Activity {
    private static final int INK = 0xff10151b;
    private static final int MUTED = 0xff6f7074;
    private static final int BLUE = 0xff2c5dad;
    private static final int RIDE_BLUE = 0xff0d61b9;
    private static final int PAPER = 0xfff9f6ed;
    private static final int TAB_SELECTED = 0xfff2f1ed;
    private static final int PROFILE_TILE = 0xffe5e4df;
    private static final int WHITE = 0xfffdfdfd;
    private static final int DIVIDER = 0xffebedef;
    private static final int MATCH = -1;
    private static final int WRAP = -2;
    private static final String[] CLASSES = {"Business", "Van/SUV"};
    private static final String[] RIDE_CLASSES = {"Business", "SUV/Van", "First"};
    private static final String[] TABS = {"Offers", "Rides", "You"};
    private static final String[] TAB_ICONS = {"bag", "car", "person"};

    private record Offer(String time, String listDate, String detailDate, int vehicle,
                         String flight, String pickup, String pickupAddress, String dropoff,
                         String address, String estimate, String note, String payout) {}

    private final Offer[] OFFERS = {
        new Offer("8:10 PM", "Tue, Dec 01", "Tue, 01 Dec", 0, "XE420", "HPN",
            "240 Airport Road, White Plains, NY 10604", "The Plaza",
            "768 5th Avenue, New York, NY 10019", "33.9 mi · 50 min est.",
            "Please meet at the arrivals exit after baggage claim.", "$153.70"),
        new Offer("8:48 PM", "Tue, Dec 01", "Tue, 01 Dec", 1, "UA614", "EWR",
            "Newark Liberty International Airport, Newark, NJ", "Lincoln Center",
            "10 Lincoln Center Plaza, New York, NY 10023", "17.6 mi · 34 min est.", "", "$105.61"),
        new Offer("4:50 PM", "Wed, Dec 02", "Wed, 02 Dec", 1, "AA1253", "LGA",
            "LaGuardia Airport, Queens, NY", "Marriott Marquis",
            "1535 Broadway, New York, NY 10036", "10.2 mi · 38 min est.", "", "$118.40")
    };

    private static final String PAST_DRIVER = "driver";
    private static final String PAST_PLATE = "plate";
    private static final String DEFAULT_PAST_DRIVER = "Sergio";
    private static final String DEFAULT_PAST_PLATE = "T768982C";

    private record PastRide(String id, int hoursAgo, String pickup, String dropOff, int vehicle) {}

    // The demo list is rendered from the most recent pickup to the oldest.
    private static final PastRide[] PAST_RIDES = {
        new PastRide("prince", 2, "183 Prince St", "Trump Tower", 1),
        new PastRide("knickerbocker", 4, "LGA", "The Knickerbocker", 1),
        new PastRide("avenues", 7, "74 W Washington Pl", "Avenues: The World School Science Center", 0),
        new PastRide("newark", 24, "EWR", "16 W 77th St", 0),
        new PastRide("teterboro", 27, "Mastercard", "Signature Aviation TEB South - Teterboro", 1),
        new PastRide("seville", 31, "Hotel Seville NoMad - The Unbound Collection", "JFK", 1)
    };

    private static final DateTimeFormatter RIDE_DATE = DateTimeFormatter.ofPattern("EEE, dd MMM", Locale.US);
    private static final DateTimeFormatter RIDE_TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.US);

    private enum RideField {
        BOOKING("Booking number", "670390802", "670390803", true),
        DATE("Date (YYYY-MM-DD)", "2026-12-01", "2026-12-03", true),
        TIME("Pickup time (24-hour HH:mm)", "10:43", "21:15", true),
        ORIGINAL_TIME("Original pickup time (24-hour HH:mm)", "11:11", "", false),
        DRIVER("Driver name", "Julian Palokaj", "Albert Lalaj", true),
        PLATE("License plate", "IJMPI", "DASTY", true),
        PICKUP("Pickup name", "LGA · Terminal C", "Guastavino's", true),
        DROPOFF("Drop-off name", "575 Fifth Ave", "Four Seasons Downtown", true),
        ADDRESS("Pickup address", "LaGuardia Airport Terminal C, Queens, NY 11371",
            "409 E 59th St, New York, NY 10022", true),
        DROPOFF_ADDRESS("Drop-off address", "575 Fifth Ave, New York, NY 10019", "27 Barclay St, New York, NY 10007", false),
        INSTRUCTIONS("Pickup instructions", "At Terminal C, coordinate curbside pickup for faster service, "
            + "or meet your chauffeur at baggage claim.", "", false),
        DURATION("Ride duration", "8 hours", "2 hours", true),
        DISTANCE("Included distance", "320 km", "80 km", false),
        FLIGHT("Flight number", "DL1791", "", false),
        PASSENGER("Passenger name", "Mr. Alex Morgan", "Ms. Taylor Reed", true),
        PHONE("Passenger phone number", "(203) 555-5546", "(203) 555-5546", true),
        NOTE("Ride notes", "First stop: 575 Fifth Ave. Use the entrance on 47th Street. "
            + "Final stop: Four Seasons Downtown, 27 Barclay Street.", "", false);

        final String label;
        final String active;
        final String scheduled;
        final boolean required;

        RideField(String label, String active, String scheduled, boolean required) {
            this.label = label;
            this.active = active;
            this.scheduled = scheduled;
            this.required = required;
        }
    }

    private static final String PROFILE_NAME = "driverName";
    private static final String PROFILE_RATING = "rating";
    private static final String PROFILE_STREAK = "streak";
    private static final String DEFAULT_NAME = "Sergio Garcia";
    private static final String DEFAULT_RATING = "4.806";
    private static final String DEFAULT_STREAK = "6";

    private SharedPreferences demoProfile;
    private SharedPreferences demoDisplay;
    private SharedPreferences demoRide;
    private SharedPreferences demoPastRides;
    private LinearLayout pastRideList;
    private int openRide = -1;

    private String rideValue(int ride, RideField field) {
        return ride == 0 ? demoRide.getString(field.name(), field.active) : field.scheduled;
    }

    private LocalDate rideDate(int ride) {
        return LocalDate.parse(rideValue(ride, RideField.DATE));
    }

    private String rideTime(String value) {
        return LocalTime.parse(value).format(RIDE_TIME);
    }

    private int rideClass(int ride) {
        return ride == 0 ? Math.max(0, Math.min(RIDE_CLASSES.length - 1, demoRide.getInt("serviceClass", 1))) : 0;
    }

    private final boolean[] rideClasses = {true, true, true};
    private boolean pastRides;
    private final boolean[] visible = {true, true};
    private FrameLayout root;
    private ScrollView offerScroll;
    private FrameLayout detailOverlay;
    private int scrollY;
    private int tab;
    private int detail = -1;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        demoProfile = getSharedPreferences("demo_profile", MODE_PRIVATE);
        demoDisplay = getSharedPreferences("demo_display", MODE_PRIVATE);
        demoRide = getSharedPreferences("demo_active_ride", MODE_PRIVATE);
        demoPastRides = getSharedPreferences("demo_past_rides", MODE_PRIVATE);
        migratePastAssignment();
        migrateRideEditor();
        resetDemoDates(state == null);
        demoDisplay.edit().putBoolean("sampleOffers", true)
            .putBoolean("sampleUpcoming", true).apply();
        if (state != null) {
            visible[0] = state.getBoolean("business", true);
            visible[1] = state.getBoolean("van", true);
            rideClasses[0] = state.getBoolean("rideBusiness", true);
            rideClasses[1] = state.getBoolean("rideSuv", true);
            rideClasses[2] = state.getBoolean("rideFirst", true);
            pastRides = state.getBoolean("pastRides");
            tab = state.getInt("tab");
            detail = state.getInt("detail", -1);
            openRide = state.getInt("openRide", -1);
            scrollY = state.getInt("scrollY");
        }
        render();
    }

    private void resetDemoDates(boolean newSession) {
        ZonedDateTime now = ZonedDateTime.now();
        ZonedDateTime pickup = now.plusHours(5);
        String time = pickup.format(RIDE_TIME);
        String listDate = pickup.format(DateTimeFormatter.ofPattern("EEE, MMM dd", Locale.US));
        String detailDate = pickup.format(RIDE_DATE);
        for (int index = 0; index < OFFERS.length; index++) {
            Offer previous = OFFERS[index];
            OFFERS[index] = new Offer(time, listDate, detailDate, previous.vehicle(),
                previous.flight(), previous.pickup(), previous.pickupAddress(), previous.dropoff(),
                previous.address(), previous.estimate(), previous.note(), previous.payout());
        }
        if (newSession) demoRide.edit()
            .putString(RideField.DATE.name(), now.toLocalDate().toString())
            .putString(RideField.TIME.name(), now.format(DateTimeFormatter.ofPattern("HH:mm", Locale.US)))
            .apply();
    }

    @Override protected void onRestart() {
        super.onRestart();
        if (pastRideList != null) showPastRides(pastRideList);
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        rememberScroll();
        state.putBoolean("business", visible[0]);
        state.putBoolean("van", visible[1]);
        state.putBoolean("rideBusiness", rideClasses[0]);
        state.putBoolean("rideSuv", rideClasses[1]);
        state.putBoolean("rideFirst", rideClasses[2]);
        state.putBoolean("pastRides", pastRides);
        state.putInt("tab", tab);
        state.putInt("detail", detail);
        state.putInt("openRide", openRide);
        state.putInt("scrollY", scrollY);
        super.onSaveInstanceState(state);
    }

    @Override public void onBackPressed() {
        if (detail >= 0) {
            closeDetails();
        } else if (openRide >= 0) {
            openRide = -1;
            render();
        } else if (tab != 0) {
            tab = 0;
            render();
        } else {
            super.onBackPressed();
        }
    }

    private void rememberScroll() {
        if (offerScroll != null) scrollY = offerScroll.getScrollY();
    }

    private void render() {
        root = new FrameLayout(this) {
            private final Paint navigationBackground = new Paint();

            @Override protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                // The system navigation area is white below the warm page background.
                navigationBackground.setColor(Color.WHITE);
                canvas.drawRect(0, getHeight() - getPaddingBottom(), getWidth(), getHeight(),
                    navigationBackground);
            }
        };
        root.setBackgroundColor(openRide >= 0 ? 0xffc8dff3 : PAPER);
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            getWindow().setNavigationBarContrastEnforced(false);
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets bars = insets.getInsets(
                    android.view.WindowInsets.Type.systemBars() | android.view.WindowInsets.Type.displayCutout());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return insets;
            });
        } else {
            getWindow().setStatusBarColor(openRide >= 0 ? 0xffc8dff3 : PAPER);
            getWindow().setNavigationBarColor(Color.WHITE);
        }
        setContentView(root);
        offerScroll = null;
        detailOverlay = null;
        pastRideList = null;

        LinearLayout page = column();
        root.addView(page, new FrameLayout.LayoutParams(MATCH, MATCH));
        if (openRide >= 0) {
            showRideDetails(page, openRide);
            return;
        }
        if (tab == 0) {
            int count = 0;
            if (demoDisplay.getBoolean("sampleOffers", false)) {
                for (Offer offer : OFFERS) if (visible[offer.vehicle()]) count++;
            }
            offersHeader(page, count);
            if (count == 0) {
                empty(page, "No offers at this time", "Available ride offers will be here", false);
            } else {
                LinearLayout content = scrollContent(page);
                for (int index = 0; index < OFFERS.length; index++) {
                    Offer offer = OFFERS[index];
                    if (!visible[offer.vehicle()]) continue;
                    final int selection = index;
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(MATCH, WRAP);
                    params.bottomMargin = dp(9);
                    content.addView(card(offer, () -> showDetails(selection)), params);
                }
                ScrollView scroll = offerScroll;
                scroll.post(() -> scroll.scrollTo(0, scrollY));
            }
        } else if (tab == 1) {
            showRides(page);
        } else {
            showYou(page);
        }
        navigation();
        if (detail >= 0) showDetails(detail);
    }

    private void offersHeader(LinearLayout page, int count) {
        FrameLayout header = new FrameLayout(this);
        page.addView(header, new LinearLayout.LayoutParams(MATCH, dp(66)));
        TextView label = text("Offers (" + count + ")", 26, INK, false);
        label.setTypeface(Typeface.create("serif", Typeface.NORMAL));
        label.setGravity(Gravity.CENTER);
        // The Android header centers the title slightly toward the leading edge.
        label.setPaddingRelative(0, 0, dp(30), 0);
        header.addView(label, new FrameLayout.LayoutParams(MATCH, MATCH));
        addHeaderControl(header, "filter", "Filter offers",
            () -> showFilter(CLASSES, visible, "sampleOffers", "Show sample offers"));
    }

    private void addHeaderControl(FrameLayout header, String symbol, String description, Runnable action) {
        View button = new Icon(symbol, INK, 20);
        button.setBackground(touchBackground(WHITE, 18, 0));
        button.setElevation(dp(3));
        button.setContentDescription(description);
        button.setOnClickListener(view -> action.run());
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(dp(32), dp(32),
            Gravity.CENTER_VERTICAL | Gravity.END);
        params.setMarginEnd(dp(15));
        header.addView(button, params);
    }

    private LinearLayout scrollContent(LinearLayout page) {
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        page.addView(scroll, new LinearLayout.LayoutParams(MATCH, 0, 1));
        LinearLayout content = column();
        content.setPadding(dp(20), dp(2), dp(20), dp(90));
        scroll.addView(content, new ScrollView.LayoutParams(MATCH, WRAP));
        offerScroll = scroll;
        return content;
    }

    private void empty(LinearLayout page, String title, String subtitle, boolean rides) {
        FrameLayout body = new FrameLayout(this);
        page.addView(body, new LinearLayout.LayoutParams(MATCH, 0, 1));
        LinearLayout message = column();
        message.setPadding(dp(20), 0, dp(20), 0);
        FrameLayout.LayoutParams placement = new FrameLayout.LayoutParams(MATCH, WRAP, Gravity.CENTER);
        placement.topMargin = dp(22);
        body.addView(message, placement);

        TextView heading = text(title, rides ? 26 : 16, INK, !rides);
        heading.setGravity(Gravity.CENTER);
        if (rides) heading.setTypeface(Typeface.create("serif", Typeface.NORMAL));
        message.addView(heading, new LinearLayout.LayoutParams(MATCH, WRAP));

        TextView description = text(subtitle, rides ? 16 : 14, rides ? INK : MUTED, false);
        description.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams spacing = new LinearLayout.LayoutParams(MATCH, WRAP);
        spacing.topMargin = dp(rides ? 10 : 11);
        message.addView(description, spacing);
    }

    private void showYou(LinearLayout page) {
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        page.addView(scroll, new LinearLayout.LayoutParams(MATCH, MATCH));
        LinearLayout content = column();
        content.setPadding(dp(15), 0, dp(15), dp(76));
        scroll.addView(content, new ScrollView.LayoutParams(MATCH, WRAP));

        FrameLayout toolbar = new FrameLayout(this);
        content.addView(toolbar, new LinearLayout.LayoutParams(MATCH, dp(66)));
        View bell = new Icon("bell", INK, 21);
        bell.setBackground(touchBackground(WHITE, 18, 0));
        bell.setElevation(dp(3));
        bell.setContentDescription("Notifications");
        bell.setOnClickListener(view -> new AlertDialog.Builder(this)
            .setTitle("Notifications")
            .setMessage("No new notifications.")
            .setNegativeButton("Close", null)
            .setPositiveButton("Edit profile", (dialog, button) -> editDemoProfile())
            .show());
        toolbar.addView(bell, new FrameLayout.LayoutParams(dp(32), dp(32), Gravity.CENTER_VERTICAL | Gravity.END));

        LinearLayout profile = row();
        profile.setGravity(Gravity.CENTER_VERTICAL);
        profile.setBackground(touchBackground(Color.TRANSPARENT, 18, 0));
        content.addView(profile, new LinearLayout.LayoutParams(MATCH, WRAP));
        View avatar = new Icon("person", 0xff8c8f8c, 34);
        avatar.setBackground(shape(0xffdeded9, 32, 0));
        profile.addView(avatar, new LinearLayout.LayoutParams(dp(60), dp(60)));
        LinearLayout identity = column();
        identity.setPadding(dp(15), 0, dp(6), 0);
        profile.addView(identity, new LinearLayout.LayoutParams(0, WRAP, 1));
        String driverName = demoProfile.getString(PROFILE_NAME, DEFAULT_NAME);
        TextView name = text(driverName, 26, INK, false);
        name.setTypeface(Typeface.create("serif", Typeface.NORMAL));
        identity.addView(name);
        identity.addView(text("Profile details", 16, MUTED, false));
        profile.addView(new Icon("chevron", INK), new LinearLayout.LayoutParams(dp(20), dp(24)));
        profile.setOnClickListener(view -> showYouMessage("Profile details", driverName + "\nDemo chauffeur profile."));

        int tile = PROFILE_TILE;
        LinearLayout survey = row();
        survey.setGravity(Gravity.CENTER_VERTICAL);
        survey.setPadding(dp(15), dp(14), dp(14), dp(14));
        survey.setMinimumHeight(dp(91));
        survey.setBackground(touchBackground(tile, 16, 0));
        LinearLayout.LayoutParams surveyParams = new LinearLayout.LayoutParams(MATCH, WRAP);
        surveyParams.topMargin = dp(19);
        content.addView(survey, surveyParams);
        View feedback = new Icon("feedback", INK);
        feedback.setBackground(shape(0xffd9d9d4, 22, 0));
        survey.addView(feedback, new LinearLayout.LayoutParams(dp(38), dp(38)));
        LinearLayout surveyCopy = column();
        surveyCopy.setPadding(dp(14), 0, dp(7), 0);
        survey.addView(surveyCopy, new LinearLayout.LayoutParams(0, WRAP, 1));
        surveyCopy.addView(text("New sentiment survey out now", 15, INK, true));
        TextView subtitle = text("Take a minute to tell us about your experience.", 14, MUTED, false);
        subtitle.setPadding(0, dp(4), 0, 0);
        subtitle.setLineSpacing(dp(2), 1);
        surveyCopy.addView(subtitle);
        survey.addView(new Icon("chevron", INK), new LinearLayout.LayoutParams(dp(22), dp(24)));
        survey.setOnClickListener(view -> showYouMessage("Sentiment survey", "Survey submissions are simulated in this demo."));

        LinearLayout ratings = row();
        LinearLayout.LayoutParams ratingsParams = new LinearLayout.LayoutParams(MATCH, WRAP);
        ratingsParams.topMargin = dp(8);
        ratingsParams.bottomMargin = dp(11);
        content.addView(ratings, ratingsParams);
        addYouMetric(ratings, "star", "90-day rating",
            demoProfile.getString(PROFILE_RATING, DEFAULT_RATING), tile, 8);
        addYouMetric(ratings, "flame", "5-star streak",
            demoProfile.getString(PROFILE_STREAK, DEFAULT_STREAK), tile, 0);

        addVehicleReviews(content);
        addYouRow(content, "chauffeurs", "Chauffeurs", "Driver management is simulated in this demo.");
        addYouRow(content, "document", "Documents to confirm", "No documents need confirmation.");
        addYouRow(content, "document", "Your documents", "No documents in this demo.");
        addYouRow(content, "shield", "Security", "This demo has no sign-in or account security settings.");
        addYouRow(content, "feedback", "App feedback", "Feedback submissions are simulated in this demo.");
        addYouRow(content, "help", "Help center", "This is an offline chauffeur training app.");
        addYouRow(content, "chat", "Chat with Blacklane", "Support chat is simulated in this demo.");
        addYouRow(content, "document", "Legal", "Offline chauffeur training demo.");
        addYouRow(content, "appearance", "Appearance", "Light appearance is active.");
        divider(content, 8, 8);
        addYouRow(content, "logout", "Log out", "There is no signed-in account.");

        TextView version = text("App version: " + versionName(), 13, MUTED, false);
        version.setGravity(Gravity.CENTER);
        version.setPadding(0, dp(19), 0, 0);
        content.addView(version, new LinearLayout.LayoutParams(MATCH, WRAP));
    }

    private void addVehicleReviews(LinearLayout content) {
        LinearLayout card = column();
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setMinimumHeight(dp(111));
        card.setPadding(dp(15), dp(15), dp(14), dp(15));
        card.setBackground(touchBackground(PROFILE_TILE, 16, 0));
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(MATCH, WRAP);
        cardParams.bottomMargin = dp(23);
        content.addView(card, cardParams);

        LinearLayout header = row();
        header.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(header, new LinearLayout.LayoutParams(MATCH, WRAP));
        header.addView(text("Vehicle reviews · Success rate", 14, INK, false),
            new LinearLayout.LayoutParams(0, WRAP, 1));
        header.addView(new Icon("chevron", INK), new LinearLayout.LayoutParams(dp(22), dp(24)));
        TextView rate = text("67%", 20, INK, true);
        rate.setPadding(0, dp(8), 0, 0);
        card.addView(rate);
        card.setOnClickListener(view -> showYouMessage("Vehicle reviews",
            "Sample review success rate: 67%."));
    }

    private void editDemoProfile() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout form = column();
        form.setPadding(dp(20), dp(8), dp(20), dp(12));
        scroll.addView(form);
        EditText name = addEditField(form, "Driver name", demoProfile.getString(PROFILE_NAME, DEFAULT_NAME),
            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText rating = addEditField(form, "90-day rating", demoProfile.getString(PROFILE_RATING, DEFAULT_RATING),
            InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText streak = addEditField(form, "5-star streak", demoProfile.getString(PROFILE_STREAK, DEFAULT_STREAK),
            InputType.TYPE_CLASS_NUMBER);
        form.setFocusableInTouchMode(true);
        form.requestFocus();

        AlertDialog editor = new AlertDialog.Builder(this).setTitle("Edit profile")
            .setView(scroll).setNegativeButton("Cancel", null).setPositiveButton("Save", null).create();
        editor.show();
        editor.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button -> {
            String driverName = name.getText().toString().trim();
            String ratingValue = rating.getText().toString().trim().replace(',', '.');
            String streakValue = streak.getText().toString().trim();
            if (driverName.isEmpty()) {
                name.requestFocus();
                name.setError("Enter a driver name.");
                return;
            }
            if (!ratingValue.matches("[0-9]+([.][0-9]+)?")
                || new BigDecimal(ratingValue).compareTo(BigDecimal.valueOf(5)) > 0) {
                rating.requestFocus();
                rating.setError("Enter a rating from 0 to 5.");
                return;
            }
            if (!streakValue.matches("[0-9]+")) {
                streak.requestFocus();
                streak.setError("Enter a nonnegative whole number.");
                return;
            }

            demoProfile.edit().putString(PROFILE_NAME, driverName)
                .putString(PROFILE_RATING, ratingValue)
                .putString(PROFILE_STREAK, streakValue).apply();
            editor.dismiss();
            render();
        });
    }

    private EditText addEditField(LinearLayout form, String caption, String value, int inputType) {
        TextView label = text(caption, 13, MUTED, true);
        label.setPadding(0, dp(8), 0, 0);
        form.addView(label);
        EditText input = new EditText(this);
        input.setId(View.generateViewId());
        label.setLabelFor(input.getId());
        input.setSingleLine(true);
        input.setInputType(inputType);
        input.setText(value);
        form.addView(input, new LinearLayout.LayoutParams(MATCH, WRAP));
        return input;
    }

    private void addYouMetric(LinearLayout row, String symbol, String caption, String value, int color, int margin) {
        LinearLayout tile = column();
        tile.setPadding(dp(15), dp(15), dp(15), dp(17));
        tile.setMinimumHeight(dp(111));
        tile.setBackground(shape(color, 16, 0));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, MATCH, 1);
        params.setMarginEnd(dp(margin));
        row.addView(tile, params);
        tile.addView(new Icon(symbol, INK), new LinearLayout.LayoutParams(dp(22), dp(22)));
        TextView label = text(caption, 14, MUTED, false);
        label.setPadding(0, dp(15), 0, dp(3));
        tile.addView(label);
        tile.addView(text(value, 20, INK, true));
    }

    private void addYouRow(LinearLayout content, String icon, String title, String message) {
        LinearLayout item = detailRow(content, icon, text(title, 16, INK, false));
        item.setMinimumHeight(dp(43));
        item.setBackground(touchBackground(Color.TRANSPARENT, 10, 0));
        item.addView(new Icon("chevron", INK), new LinearLayout.LayoutParams(dp(20), dp(22)));
        item.setOnClickListener(view -> showYouMessage(title, message));
    }

    private void showYouMessage(String title, String message) {
        new AlertDialog.Builder(this).setTitle(title).setMessage(message).setPositiveButton("Close", null).show();
    }

    private String versionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException missingPackage) {
            return "Unavailable";
        }
    }

    private void showRides(LinearLayout page) {
        FrameLayout controls = new FrameLayout(this);
        page.addView(controls, new LinearLayout.LayoutParams(MATCH, dp(66)));
        LinearLayout periods = row();
        periods.setGravity(Gravity.CENTER);
        periods.setPadding(dp(4), dp(4), dp(4), dp(4));
        periods.setBackground(shape(WHITE, 24, 0));
        periods.setElevation(dp(4));
        int available = getResources().getDisplayMetrics().widthPixels - dp(108);
        controls.addView(periods, new FrameLayout.LayoutParams(Math.min(dp(222), available), dp(42), Gravity.CENTER));
        addRidePeriod(periods, "Upcoming", false);
        addRidePeriod(periods, "Past", true);

        if (!pastRides) {
            addHeaderControl(controls, "filter", "Filter rides",
                () -> showFilter(RIDE_CLASSES, rideClasses, "sampleUpcoming", "Show sample upcoming rides"));
            if (!demoDisplay.getBoolean("sampleUpcoming", false)) {
                empty(page, "No upcoming rides", "Upcoming rides will appear here.", true);
                return;
            }
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        page.addView(scroll, new LinearLayout.LayoutParams(MATCH, 0, 1));
        LinearLayout content = column();
        content.setPadding(dp(15), dp(24), dp(15), dp(76));
        content.setClipToPadding(false);
        scroll.addView(content, new ScrollView.LayoutParams(MATCH, WRAP));

        if (pastRides) {
            pastRideList = content;
            showPastRides(content);
            return;
        }

        LocalDate currentDate = null;
        int[] order = {0};
        for (int ride : order) {
            if (!rideClasses[rideClass(ride)]) continue;
            LocalDate pickupDate = rideDate(ride);
            if (!pickupDate.equals(currentDate)) {
                addRideDate(content, pickupDate, currentDate == null ? 0 : 22);
                currentDate = pickupDate;
            }
            addRideCard(content, upcomingRideCard(ride), 4);
        }
        if (content.getChildCount() == 0) {
            page.removeView(scroll);
            empty(page, "No upcoming rides", "Upcoming rides will appear here.", true);
        }
    }

    private void migratePastAssignment() {
        if (demoPastRides.contains(PAST_DRIVER)) return;

        // If v0.9 stored per-ride edits, use the newest edited card as the shared starting point.
        for (PastRide ride : PAST_RIDES) {
            String driverKey = ride.id() + ".driver";
            String plateKey = ride.id() + ".plate";
            if (demoPastRides.contains(driverKey) || demoPastRides.contains(plateKey)) {
                demoPastRides.edit()
                    .putString(PAST_DRIVER, demoPastRides.getString(driverKey, DEFAULT_PAST_DRIVER))
                    .putString(PAST_PLATE, demoPastRides.getString(plateKey, DEFAULT_PAST_PLATE))
                    .apply();
                return;
            }
        }
    }

    private void showPastRides(LinearLayout content) {
        content.removeAllViews();
        ZonedDateTime now = ZonedDateTime.now();
        String driver = demoPastRides.getString(PAST_DRIVER, DEFAULT_PAST_DRIVER);
        String plate = demoPastRides.getString(PAST_PLATE, DEFAULT_PAST_PLATE);
        LocalDate currentDate = null;
        for (PastRide ride : PAST_RIDES) {
            ZonedDateTime pickup = now.minusHours(ride.hoursAgo());
            LocalDate date = pickup.toLocalDate();
            if (!date.equals(currentDate)) {
                addRideDate(content, date, currentDate == null ? 0 : 24);
                currentDate = date;
            }
            LinearLayout card = rideCard(pickup.format(RIDE_TIME), ride.pickup(), ride.dropOff(),
                driver, plate, ride.vehicle(), "");
            addRideCard(content, card, 8);
        }
    }

    private void showPastOptions() {
        new AlertDialog.Builder(this).setTitle("Past rides")
            .setMessage("Set the driver and plate shown on all past rides.")
            .setNegativeButton("Close", null)
            .setPositiveButton("Edit", (dialog, button) -> editPastAssignment())
            .show();
    }

    private void editPastAssignment() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout form = column();
        form.setPadding(dp(20), dp(8), dp(20), dp(12));
        scroll.addView(form);
        EditText driverInput = addEditField(form, "Driver name",
            demoPastRides.getString(PAST_DRIVER, DEFAULT_PAST_DRIVER),
            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText plateInput = addEditField(form, "License plate",
            demoPastRides.getString(PAST_PLATE, DEFAULT_PAST_PLATE),
            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        form.setFocusableInTouchMode(true);
        form.requestFocus();

        AlertDialog editor = new AlertDialog.Builder(this).setTitle("Edit past rides")
            .setView(scroll).setNegativeButton("Cancel", null).setPositiveButton("Save", null).create();
        editor.show();
        editor.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button -> {
            String driverName = driverInput.getText().toString().trim();
            String licensePlate = plateInput.getText().toString().trim();
            if (driverName.isEmpty()) {
                driverInput.requestFocus();
                driverInput.setError("Enter a driver name.");
                return;
            }
            if (licensePlate.isEmpty()) {
                plateInput.requestFocus();
                plateInput.setError("Enter a license plate.");
                return;
            }

            demoPastRides.edit().putString(PAST_DRIVER, driverName)
                .putString(PAST_PLATE, licensePlate).apply();
            editor.dismiss();
            if (pastRideList != null) showPastRides(pastRideList);
        });
    }

    private void addRideDate(LinearLayout content, LocalDate date, int topMargin) {
        TextView label = text(date.format(RIDE_DATE), 22, INK, false);
        label.setTypeface(Typeface.create("serif", Typeface.NORMAL));
        if (android.os.Build.VERSION.SDK_INT >= 28) {
            label.setAccessibilityHeading(true);
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(MATCH, WRAP);
        params.topMargin = dp(topMargin);
        params.bottomMargin = dp(17);
        content.addView(label, params);
    }

    private void addRideCard(LinearLayout content, LinearLayout card, int gap) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(MATCH, WRAP);
        params.bottomMargin = dp(gap);
        content.addView(card, params);
    }

    private void addRidePeriod(LinearLayout periods, String label, boolean past) {
        boolean selected = pastRides == past;
        TextView segment = text(label, 16, selected ? Color.WHITE : INK, true);
        segment.setGravity(Gravity.CENTER);
        segment.setSelected(selected);
        segment.setBackground(touchBackground(selected ? RIDE_BLUE : Color.TRANSPARENT, 22, 0));
        segment.setOnClickListener(view -> {
            if (pastRides != past) {
                pastRides = past;
                render();
            }
        });
        if (past && selected) {
            segment.setOnLongClickListener(view -> {
                showPastOptions();
                return true;
            });
        }
        periods.addView(segment, new LinearLayout.LayoutParams(0, MATCH, 1));
    }

    private LinearLayout upcomingRideCard(int ride) {
        LinearLayout card = rideCard(
            rideTime(rideValue(ride, RideField.TIME)),
            ride == 0 && pickupOption() < 3 ? PICKUP_OPTIONS[pickupOption()]
                : rideValue(ride, RideField.PICKUP).split(" · ", 2)[0],
            ride == 0 ? dropoffCardLabel() : rideValue(ride, RideField.DURATION),
            rideValue(ride, RideField.DRIVER).split(" ", 2)[0],
            rideValue(ride, RideField.PLATE), rideClass(ride),
            ride == 0 ? RIDE_STATUS_LABELS[rideStatus()] : "");
        card.setBackground(touchBackground(WHITE, 15, 0));
        card.setOnClickListener(view -> {
            openRide = ride;
            render();
        });
        return card;
    }

    private LinearLayout rideCard(String pickupTime, String pickup, String destinationOrDuration,
                                  String firstName, String plate, int vehicle, String rideStatusLabel) {
        LinearLayout card = column();
        card.setPadding(dp(12), dp(14), dp(12), dp(14));
        card.setBackground(shape(WHITE, 15, 0));
        card.setElevation(dp(4));

        LinearLayout main = row();
        main.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(main, new LinearLayout.LayoutParams(MATCH, WRAP));

        LinearLayout timeColumn = column();
        timeColumn.setGravity(Gravity.CENTER_HORIZONTAL);
        main.addView(timeColumn, new LinearLayout.LayoutParams(0, WRAP, 1));
        TextView time = text(pickupTime, 16, INK, true);
        time.setGravity(Gravity.CENTER);
        timeColumn.addView(time);
        if (!rideStatusLabel.isEmpty()) {
            TextView status = text(rideStatusLabel, 12, RIDE_BLUE, true);
            status.setGravity(Gravity.CENTER);
            if (rideStatusLabel.equals("POB")) status.setContentDescription("Passenger on board");
            status.setPadding(0, dp(3), 0, 0);
            timeColumn.addView(status);
        }

        LinearLayout route = column();
        route.setPadding(dp(8), 0, 0, 0);
        main.addView(route, new LinearLayout.LayoutParams(0, WRAP, 3.55f));
        addRideLabel(route, "ride-pickup", pickup, 14, INK, RIDE_BLUE);
        addRideLabel(route, "ride-duration", destinationOrDuration, 14, INK, RIDE_BLUE);

        divider(card, 12, 10);

        LinearLayout footer = row();
        footer.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(footer, new LinearLayout.LayoutParams(MATCH, WRAP));
        LinearLayout assignment = row();
        assignment.setGravity(Gravity.CENTER_VERTICAL);
        footer.addView(assignment, new LinearLayout.LayoutParams(0, WRAP, 1));
        LinearLayout driver = addRideLabel(assignment, "person", firstName, 12, MUTED, MUTED);
        driver.setPadding(0, 0, dp(10), 0);
        addRideLabel(assignment, "car", plate, 12, MUTED, MUTED);
        TextView serviceClass = text(RIDE_CLASSES[vehicle], 12, MUTED, false);
        serviceClass.setGravity(Gravity.END);
        footer.addView(serviceClass, new LinearLayout.LayoutParams(WRAP, WRAP));
        return card;
    }

    private LinearLayout addRideLabel(LinearLayout parent, String symbol, String value, int size, int color, int iconColor) {
        LinearLayout item = row();
        item.setGravity(Gravity.CENTER_VERTICAL);
        parent.addView(item, new LinearLayout.LayoutParams(WRAP, WRAP));
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(16), dp(19));
        iconParams.setMarginEnd(dp(5));
        item.addView(new Icon(symbol, iconColor), iconParams);
        TextView label = text(value, size, color, false);
        if (pastRides || symbol.equals("ride-pickup") || symbol.equals("ride-duration")) {
            label.setMaxLines(1);
            label.setEllipsize(TextUtils.TruncateAt.END);
        }
        item.addView(label, new LinearLayout.LayoutParams(WRAP, WRAP));
        return item;
    }

    private void showRideDetails(LinearLayout page, int ride) {
        FrameLayout toolbar = new FrameLayout(this);
        page.addView(toolbar, new LinearLayout.LayoutParams(MATCH, dp(53)));
        View back = rideAction("back", "Back to rides", this::onBackPressed);
        FrameLayout.LayoutParams backParams = new FrameLayout.LayoutParams(dp(36), dp(36),
            Gravity.START | Gravity.CENTER_VERTICAL);
        backParams.setMarginStart(dp(15));
        toolbar.addView(back, backParams);
        View help = rideAction("help", ride == 0 ? "Ride options" : "Ride help", () -> showRideOptions(ride));
        FrameLayout.LayoutParams helpParams = new FrameLayout.LayoutParams(dp(36), dp(36),
            Gravity.END | Gravity.CENTER_VERTICAL);
        helpParams.setMarginEnd(dp(15));
        toolbar.addView(help, helpParams);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        GradientDrawable sheet = shape(WHITE, 0, 0);
        float corner = dp(30);
        sheet.setCornerRadii(new float[] {corner, corner, corner, corner, 0, 0, 0, 0});
        scroll.setBackground(sheet);
        scroll.setClipToOutline(true);
        page.addView(scroll, new LinearLayout.LayoutParams(MATCH, 0, 1));
        LinearLayout content = column();
        content.setPadding(dp(16), dp(8), dp(16), dp(28));
        scroll.addView(content, new ScrollView.LayoutParams(MATCH, WRAP));

        View handle = new View(this);
        handle.setBackground(shape(0xffc9ccce, 4, 0));
        LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(dp(62), dp(6));
        handleParams.gravity = Gravity.CENTER_HORIZONTAL;
        handleParams.bottomMargin = dp(13);
        content.addView(handle, handleParams);

        addCentered(content, "Booking no:", 16, INK, false);
        addCentered(content, rideValue(ride, RideField.BOOKING), 30, INK, true);
        addCentered(content, rideValue(ride, RideField.DRIVER) + " · " + rideValue(ride, RideField.PLATE)
            + " · " + RIDE_CLASSES[rideClass(ride)], 15, MUTED, false);
        divider(content, 17, 17);

        LinearLayout timeBlock = column();
        detailRow(content, "clock", timeBlock);
        LinearLayout times = row();
        times.setGravity(Gravity.CENTER_VERTICAL);
        timeBlock.addView(times);
        times.addView(text(rideTime(rideValue(ride, RideField.TIME)), 16, INK, true));
        boolean airportPickup = ride == 0 && pickupOption() < 3;
        String original = airportPickup ? rideValue(ride, RideField.ORIGINAL_TIME) : "";
        if (!original.isEmpty()) {
            TextView previous = text(rideTime(original), 14, MUTED, false);
            previous.setPaintFlags(previous.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            previous.setPadding(dp(7), 0, dp(4), 0);
            times.addView(previous);
            times.addView(new Icon("info", MUTED), new LinearLayout.LayoutParams(dp(17), dp(17)));
        }
        String flight = airportPickup ? rideValue(ride, RideField.FLIGHT) : "";
        TextView timeContext = text(flight.isEmpty() ? rideDate(ride).format(RIDE_DATE)
            : "Adjusts with flight status", 14, MUTED, false);
        timeContext.setPadding(0, dp(3), 0, 0);
        timeBlock.addView(timeContext);
        if (!flight.isEmpty()) {
            TextView flightLabel = text(flight, 16, INK, true);
            flightLabel.setPadding(0, dp(13), 0, 0);
            LinearLayout flightRow = detailRow(content, "plane", flightLabel);
            flightRow.setGravity(Gravity.BOTTOM);
        }
        divider(content, 17, 16);

        String address = rideValue(ride, RideField.ADDRESS);
        LinearLayout routeSection = new LinearLayout(this) {
            private final Paint connector = new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void dispatchDraw(Canvas canvas) {
                float x = dp(10);
                float end = getChildAt(getChildCount() - 1).getTop() + dp(19);
                connector.setColor(0xffc2c4c6);
                connector.setStrokeWidth(dp(1));
                canvas.drawLine(x, dp(23), x, end, connector);
                super.dispatchDraw(canvas);
            }
        };
        routeSection.setOrientation(LinearLayout.VERTICAL);
        content.addView(routeSection);
        LinearLayout stop = column();
        LinearLayout pickupRow = detailRow(routeSection, "ride-pickup", stop);
        pickupRow.setGravity(Gravity.TOP);
        LinearLayout pickupTitle = row();
        pickupTitle.setGravity(Gravity.CENTER_VERTICAL);
        stop.addView(pickupTitle);
        pickupTitle.addView(text(rideValue(ride, RideField.PICKUP), 16, INK, true),
            new LinearLayout.LayoutParams(0, WRAP, 1));
        pickupTitle.addView(new Icon("chevron", INK), new LinearLayout.LayoutParams(dp(24), dp(24)));
        String instructions = rideValue(ride, RideField.INSTRUCTIONS);
        boolean airportTemplate = airportPickup;
        TextView pickupText = text(airportTemplate ? instructions :
            (instructions.isEmpty() ? address : address + ". " + instructions), 14, MUTED, false);
        pickupText.setLineSpacing(dp(3), 1);
        pickupText.setPadding(0, dp(3), 0, 0);
        stop.addView(pickupText);
        stop.setBackground(touchBackground(Color.TRANSPARENT, 8, 0));
        stop.setOnClickListener(view -> showMapPicker(address));

        if (airportPickup && demoRide.getBoolean("meetAndGreet", true)) {
            TextView meet = text("ⓘ Meet & greet pickup", 14, RIDE_BLUE, false);
            meet.setPadding(dp(30), dp(14), 0, 0);
            routeSection.addView(meet);
        }
        LinearLayout duration = column();
        LinearLayout durationRow = detailRow(routeSection, "ride-duration", duration);
        durationRow.setPadding(0, dp(15), 0, 0);
        durationRow.setGravity(Gravity.TOP);
        boolean hourly = ride != 0 || dropoffOption() == 4;
        if (hourly) {
            duration.addView(text(ride == 0 ? DemoRideData.hoursLabel(hourlyHours()) : rideValue(ride, RideField.DURATION), 16, INK, true));
        } else {
            LinearLayout destinationTitle = row();
            destinationTitle.setGravity(Gravity.CENTER_VERTICAL);
            duration.addView(destinationTitle, new LinearLayout.LayoutParams(MATCH, WRAP));
            destinationTitle.addView(text(rideValue(ride, RideField.DROPOFF), 16, INK, true),
                new LinearLayout.LayoutParams(0, WRAP, 1));
            destinationTitle.addView(new Icon("chevron", INK), new LinearLayout.LayoutParams(dp(24), dp(24)));
            String destination = rideValue(ride, RideField.DROPOFF_ADDRESS);
            if (!destination.equals(rideValue(ride, RideField.DROPOFF))) {
                TextView destinationAddress = text(destination, 14, MUTED, false);
                destinationAddress.setLineSpacing(dp(3), 1);
                destinationAddress.setPadding(0, dp(3), 0, 0);
                duration.addView(destinationAddress);
            }
            String mapAddress = dropoffOption() < 3 ? AIRPORT_PICKUPS[dropoffOption()][1] : destination;
            duration.setBackground(touchBackground(Color.TRANSPARENT, 8, 0));
            duration.setOnClickListener(view -> showMapPicker(mapAddress));
        }
        String distance = ride == 0 ? (hourly ? (hourlyHours() * 40) + " km" : tripDistanceLabel())
            : rideValue(ride, RideField.DISTANCE);
        if (!distance.isEmpty()) {
            TextView included = text((hourly ? "incl. " : "") + distance, 14, MUTED, false);
            included.setPadding(0, dp(4), 0, 0);
            duration.addView(included);
        }
        divider(content, 17, 10);

        String passenger = rideValue(ride, RideField.PASSENGER);
        LinearLayout passengerRow = detailRow(content, "person", text(passenger, 16, INK, true));
        passengerRow.addView(rideAction("message", "Message passenger", () -> dialPassenger()),
            new LinearLayout.LayoutParams(dp(36), dp(36)));
        passengerRow.addView(rideAction("phone", "Call passenger", () -> dialPassenger()),
            new LinearLayout.LayoutParams(dp(36), dp(36)));

        LinearLayout sign = detailRow(content, "sign", text("Pickup sign", 16, INK, true));
        sign.setPadding(0, dp(10), 0, dp(10));
        sign.addView(new Icon("chevron", INK), new LinearLayout.LayoutParams(dp(24), dp(24)));
        sign.setBackground(touchBackground(Color.TRANSPARENT, 8, 0));
        sign.setOnClickListener(view -> startActivity(new Intent(this, PickupSignActivity.class)
            .putExtra(PickupSignActivity.PASSENGER_NAME, passenger)));

        String note = rideValue(ride, RideField.NOTE);
        if (!note.isEmpty()) {
            TextView notes = text(note, 16, INK, false);
            notes.setLineSpacing(dp(3), 1);
            LinearLayout noteRow = detailRow(content, "quote", notes);
            noteRow.setGravity(Gravity.TOP);
            noteRow.setPadding(0, dp(7), 0, 0);
        }
    }

    private View rideAction(String symbol, String description, Runnable action) {
        View view = new Icon(symbol, INK);
        view.setBackground(touchBackground(0xfff7fafd, 22, 0));
        view.setContentDescription(description);
        view.setOnClickListener(button -> action.run());
        return view;
    }

    private void addCentered(LinearLayout parent, String value, int size, int color, boolean bold) {
        TextView label = text(value, size, color, bold);
        label.setGravity(Gravity.CENTER);
        label.setPadding(0, dp(3), 0, 0);
        parent.addView(label, new LinearLayout.LayoutParams(MATCH, WRAP));
    }

    private LinearLayout detailRow(LinearLayout parent, String symbol, View value) {
        LinearLayout item = row();
        item.setGravity(Gravity.CENTER_VERTICAL);
        parent.addView(item, new LinearLayout.LayoutParams(MATCH, WRAP));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(20), dp(22));
        params.setMarginEnd(dp(10));
        int color = symbol.startsWith("ride-") ? RIDE_BLUE : INK;
        item.addView(new Icon(symbol, color), params);
        item.addView(value, new LinearLayout.LayoutParams(0, WRAP, 1));
        return item;
    }

    private void showDemoContact(String action) {
        new AlertDialog.Builder(this).setTitle(action)
            .setMessage("Passenger contact is simulated in this demo.")
            .setPositiveButton("Close", null).show();
    }

    private void dialPassenger() {
        String phone = rideValue(0, RideField.PHONE).trim();
        if (phone.isEmpty()) {
            new AlertDialog.Builder(this).setTitle("No phone number")
                .setMessage("Add a passenger phone number in the demo ride editor.")
                .setPositiveButton("Close", null).show();
            return;
        }
        Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(phone)));
        try {
            startActivity(dial);
        } catch (ActivityNotFoundException missingDialer) {
            new AlertDialog.Builder(this).setTitle("Phone unavailable")
                .setMessage("No phone dialer is installed on this device.")
                .setPositiveButton("Close", null).show();
        }
    }

    private void showRideOptions(int ride) {
        AlertDialog.Builder options = new AlertDialog.Builder(this).setTitle("Ride help")
            .setMessage("This is an offline training ride.").setNegativeButton("Close", null);
        if (ride == 0) options.setPositiveButton("Edit demo ride", (dialog, button) -> editDemoRide());
        options.show();
    }

    private static final String[] PICKUP_OPTIONS = {"JFK", "EWR", "LGA", "NYC"};
    private static final String[] DROPOFF_OPTIONS = {"JFK", "EWR", "LGA", "NYC", "Hourly"};
    private static final String[] RIDE_STATUSES = {"Scheduled", "On the way", "At pickup", "Passenger on board (POB)"};
    private static final String[] RIDE_STATUS_LABELS = {"", "On the way", "At pickup", "POB"};
    private static final String[][] AIRPORT_DROPOFFS = {
        {"John F. Kennedy International Airport New York (JFK)", "NY 11430 New York, Queens, New York"},
        {"Newark Liberty International Airport (EWR)", "07114 Newark, Newark"},
        {"New York LaGuardia Airport (LGA)", "NY 11371 New York, Queens, New York"}
    };
    // Display instructions transcribed from the supplied templates; address is for navigation.
    private static final String[][] AIRPORT_PICKUPS = {
        {"John F. Kennedy International Airport New York (JFK)",
         "John F. Kennedy International Airport, Queens, NY 11430",
         "Construction: T1, T4, T5, T7:coordinate curbside pickup with your chauffeur. T8 domestic: meet at baggage claim; T8 international: meet after customs. Emirates guests: meet the Emirates greeter after customs., NY 11430 New York, Queens, New York"},
        {"Newark Liberty International Airport (EWR)",
         "Newark Liberty International Airport, Newark, NJ 07114",
         "TA, TB, TC (Domestic): meet your chauffeur at baggage claim. TB, TC (International): meet your chauffeur after exiting customs., 07114 Newark, Newark"},
        {"New York LaGuardia Airport (LGA)",
         "LaGuardia Airport, Queens, NY 11371",
         "Construction: TA (Marine Air Terminal): coordinate curbside pickup with your chauffeur. TB: Meet your chauffeur at the baggage claim assigned to your flight. TC: coordinate curbside pickup for faster service, or meet your chauffeur at baggage claim (longer walk)., NY 11371 New York, Queens, New York"}
    };

    private int pickupOption() {
        String saved = demoRide.getString("pickupOption", "");
        if (saved.equals("Hourly")) return 3;
        for (int i = 0; i < PICKUP_OPTIONS.length; i++) {
            if (PICKUP_OPTIONS[i].equals(saved)) return i;
        }
        return Arrays.asList(PICKUP_OPTIONS).indexOf(DemoRideData.airportCode(rideValue(0, RideField.PICKUP)));
    }

    private int dropoffOption() {
        String saved = demoRide.getString("dropoffOption", "");
        for (int i = 0; i < DROPOFF_OPTIONS.length; i++) {
            if (DROPOFF_OPTIONS[i].equals(saved)) return i;
        }
        if (DemoRideData.parseHours(rideValue(0, RideField.DURATION), -1) > 0) return 4;
        return Arrays.asList(DROPOFF_OPTIONS).indexOf(DemoRideData.airportCode(rideValue(0, RideField.DROPOFF)));
    }

    private int hourlyHours() {
        return Math.max(1, Math.min(24, demoRide.getInt("hourlyHours", 8)));
    }

    private int rideStatus() {
        return Math.max(0, Math.min(RIDE_STATUSES.length - 1, demoRide.getInt("rideStatus",
            demoRide.getBoolean("passengerOnBoard", true) ? 3 : 0)));
    }

    private String tripDistanceLabel() {
        String distance = demoRide.getString("tripDistanceKm", "");
        return distance.isEmpty() ? "" : distance + " km";
    }

    private String dropoffCardLabel() {
        int option = dropoffOption();
        if (option == 4) return DemoRideData.hoursLabel(hourlyHours());
        if (option < 3) return DROPOFF_OPTIONS[option];
        return rideValue(0, RideField.DROPOFF);
    }

    private void migrateRideEditor() {
        if (demoRide.getBoolean("editorV15Migrated", false)) return;
        int pickup = pickupOption();
        int dropoff = dropoffOption();
        String legacyDuration = rideValue(0, RideField.DURATION);
        int hours = DemoRideData.parseHours(legacyDuration, 8);
        String savedPickupAddress = rideValue(0, RideField.ADDRESS);
        String cityPickup = pickup == 3 ? savedPickupAddress
            : demoRide.getString("pickupCustom0ADDRESS", "");
        String cityPickupName = pickup == 3 ? rideValue(0, RideField.PICKUP)
            : demoRide.getString("pickupCustom0PICKUP", "");
        String cityInstructions = pickup == 3 ? rideValue(0, RideField.INSTRUCTIONS)
            : demoRide.getString("pickupCustom0INSTRUCTIONS", "");
        String cityDropoff = dropoff == 3 ? rideValue(0, RideField.DROPOFF_ADDRESS) : "";
        String cityDropoffName = dropoff == 3 ? rideValue(0, RideField.DROPOFF) : "";
        if (dropoff == 3) {
            String recovered = DemoRideData.recoveredDestination(cityDropoff, legacyDuration,
                RideField.DROPOFF_ADDRESS.active);
            if (!recovered.equals(cityDropoff)) cityDropoffName = DemoRideData.addressTitle(recovered);
            cityDropoff = recovered;
            if (cityDropoffName.isEmpty() || cityDropoffName.equals("Hourly") || cityDropoffName.equals("Hourly service")) {
                cityDropoffName = DemoRideData.addressTitle(cityDropoff);
            }
        }
        String distance = dropoff == 4 ? "" : DemoRideData.distanceKm(rideValue(0, RideField.DISTANCE));
        SharedPreferences.Editor changes = demoRide.edit()
            .putString("pickupOption", PICKUP_OPTIONS[pickup])
            .putString("dropoffOption", DROPOFF_OPTIONS[dropoff])
            .putString("nycPickupAddress", cityPickup)
            .putString("nycPickupName", cityPickupName)
            .putString("nycPickupInstructions", cityInstructions)
            .putString("nycDropoffAddress", cityDropoff)
            .putString("nycDropoffName", cityDropoffName)
            .putInt("hourlyHours", hours)
            .putString("tripDistanceKm", distance == null ? "" : distance)
            .putInt("rideStatus", rideStatus());
        if (pickup < 3) {
            changes.putString(RideField.PICKUP.name(), AIRPORT_PICKUPS[pickup][0])
                .putString(RideField.ADDRESS.name(), AIRPORT_PICKUPS[pickup][1])
                .putString(RideField.INSTRUCTIONS.name(), AIRPORT_PICKUPS[pickup][2]);
        }
        if (dropoff < 3) {
            changes.putString(RideField.DROPOFF.name(), AIRPORT_DROPOFFS[dropoff][0])
                .putString(RideField.DROPOFF_ADDRESS.name(), AIRPORT_DROPOFFS[dropoff][1]);
        } else if (dropoff == 3) {
            changes.putString(RideField.DROPOFF.name(), cityDropoffName)
                .putString(RideField.DROPOFF_ADDRESS.name(), cityDropoff);
        } else {
            changes.putString(RideField.DROPOFF.name(), "")
                .putString(RideField.DROPOFF_ADDRESS.name(), "");
        }
        changes.putString(RideField.DURATION.name(), DemoRideData.hoursLabel(hours))
            .putBoolean("editorV15Migrated", true).apply();
    }

    private void editorSection(LinearLayout form, String title) {
        if (form.getChildCount() != 0) divider(form, 19, 16);
        TextView heading = text(title.toUpperCase(Locale.US), 12, RIDE_BLUE, true);
        heading.setLetterSpacing(0.06f);
        if (android.os.Build.VERSION.SDK_INT >= 28) heading.setAccessibilityHeading(true);
        form.addView(heading, new LinearLayout.LayoutParams(MATCH, WRAP));
    }

    private TextView editorLabel(LinearLayout parent, String value) {
        TextView label = text(value, 13, MUTED, true);
        label.setPadding(0, dp(10), 0, dp(5));
        parent.addView(label, new LinearLayout.LayoutParams(MATCH, WRAP));
        return label;
    }

    private EditText editorInput(LinearLayout parent, String label, String value, int type, boolean multiline) {
        TextView title = editorLabel(parent, label);
        EditText input = new EditText(this);
        input.setId(View.generateViewId());
        title.setLabelFor(input.getId());
        input.setTextSize(16);
        input.setTextColor(INK);
        input.setInputType(type | (multiline ? InputType.TYPE_TEXT_FLAG_MULTI_LINE : 0));
        input.setSingleLine(!multiline);
        if (multiline) {
            input.setMinLines(2);
            input.setMaxLines(5);
            input.setGravity(Gravity.TOP);
        }
        input.setMinHeight(dp(46));
        input.setPadding(dp(12), dp(11), dp(12), dp(11));
        input.setBackground(shape(Color.WHITE, 9, 0xffd8dce0));
        input.setText(value);
        parent.addView(input, new LinearLayout.LayoutParams(MATCH, WRAP));
        return input;
    }

    private Spinner editorChoice(LinearLayout parent, String label, String[] values, int selected) {
        TextView title = editorLabel(parent, label);
        Spinner spinner = new Spinner(this);
        spinner.setId(View.generateViewId());
        title.setLabelFor(spinner.getId());
        ArrayAdapter<String> choices = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, values);
        choices.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(choices);
        spinner.setSelection(selected);
        spinner.setPadding(dp(10), 0, dp(8), 0);
        parent.addView(spinner, new LinearLayout.LayoutParams(MATCH, dp(48)));
        return spinner;
    }

    private LinearLayout editorHalf(LinearLayout parent, boolean first) {
        LinearLayout half = column();
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, WRAP, 1);
        if (first) params.setMarginEnd(dp(10));
        parent.addView(half, params);
        return half;
    }

    private TextView editorPicker(LinearLayout parent, String label, String value) {
        TextView title = editorLabel(parent, label);
        TextView picker = text(value, 15, INK, false);
        picker.setId(View.generateViewId());
        title.setLabelFor(picker.getId());
        picker.setGravity(Gravity.CENTER_VERTICAL);
        picker.setMinHeight(dp(46));
        picker.setPadding(dp(12), dp(10), dp(10), dp(10));
        picker.setBackground(touchBackground(Color.WHITE, 9, 0xffd8dce0));
        picker.setFocusable(true);
        parent.addView(picker, new LinearLayout.LayoutParams(MATCH, WRAP));
        return picker;
    }

    private void chooseTime(TextView picker, LocalTime[] selected, boolean optional) {
        LocalTime initial = selected[0] == null ? LocalTime.now() : selected[0];
        TimePickerDialog dialog = new TimePickerDialog(this, (view, hour, minute) -> {
            selected[0] = LocalTime.of(hour, minute);
            picker.setText(selected[0].format(RIDE_TIME));
        }, initial.getHour(), initial.getMinute(), android.text.format.DateFormat.is24HourFormat(this));
        if (optional) dialog.setButton(AlertDialog.BUTTON_NEUTRAL, "Clear", (ignored, which) -> {
            selected[0] = null;
            picker.setText("Not set");
        });
        dialog.show();
    }

    private LinearLayout editorPreset(LinearLayout parent) {
        LinearLayout box = column();
        box.setBackground(shape(0xfff0f3f6, 10, 0));
        box.setPadding(dp(12), dp(12), dp(12), dp(12));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(MATCH, WRAP);
        params.topMargin = dp(5);
        parent.addView(box, params);
        return box;
    }

    private void showPreset(LinearLayout box, String name, String body) {
        box.removeAllViews();
        box.addView(text(name, 14, INK, true), new LinearLayout.LayoutParams(MATCH, WRAP));
        TextView description = text(body, 13, MUTED, false);
        description.setPadding(0, dp(6), 0, 0);
        description.setLineSpacing(dp(2), 1f);
        box.addView(description, new LinearLayout.LayoutParams(MATCH, WRAP));
    }

    private String fieldValue(EditText input) {
        return input.getText().toString().trim();
    }

    private boolean requireField(EditText input, String error) {
        if (!fieldValue(input).isEmpty()) return true;
        input.requestFocus();
        input.setError(error);
        return false;
    }

    private String retainedName(String address, String oldAddress, String oldName) {
        return address.equals(oldAddress) && !oldName.isEmpty() ? oldName : DemoRideData.addressTitle(address);
    }

    private int selectedStatus(RadioGroup group, int[] ids) {
        for (int i = 0; i < ids.length; i++) if (group.getCheckedRadioButtonId() == ids[i]) return i;
        return 0;
    }

    private void editDemoRide() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        LinearLayout form = column();
        form.setPadding(dp(20), dp(5), dp(20), dp(18));
        scroll.addView(form, new ScrollView.LayoutParams(MATCH, WRAP));
        int words = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS;
        int addressType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_POSTAL_ADDRESS;

        editorSection(form, "Booking information");
        EditText booking = editorInput(form, "Booking number", rideValue(0, RideField.BOOKING),
            InputType.TYPE_CLASS_TEXT, false);
        LocalDate[] date = {rideDate(0)};
        LocalTime[] time = {LocalTime.parse(rideValue(0, RideField.TIME))};
        String savedOriginal = rideValue(0, RideField.ORIGINAL_TIME);
        LocalTime[] original = {savedOriginal.isEmpty() ? null : LocalTime.parse(savedOriginal)};
        LinearLayout dateTime = row();
        form.addView(dateTime, new LinearLayout.LayoutParams(MATCH, WRAP));
        DateTimeFormatter editorDate = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);
        TextView datePicker = editorPicker(editorHalf(dateTime, true), "Pickup date", date[0].format(editorDate));
        TextView timePicker = editorPicker(editorHalf(dateTime, false), "Pickup time", time[0].format(RIDE_TIME));
        datePicker.setOnClickListener(view -> new DatePickerDialog(this, (calendar, year, month, day) -> {
            date[0] = LocalDate.of(year, month + 1, day);
            datePicker.setText(date[0].format(editorDate));
        }, date[0].getYear(), date[0].getMonthValue() - 1, date[0].getDayOfMonth()).show());
        timePicker.setOnClickListener(view -> chooseTime(timePicker, time, false));
        LinearLayout originalGroup = column();
        form.addView(originalGroup, new LinearLayout.LayoutParams(MATCH, WRAP));
        TextView originalPicker = editorPicker(originalGroup, "Original pickup time (optional)",
            original[0] == null ? "Not set" : original[0].format(RIDE_TIME));
        originalPicker.setOnClickListener(view -> chooseTime(originalPicker, original, true));

        editorSection(form, "Driver & vehicle");
        EditText driver = editorInput(form, "Driver name", rideValue(0, RideField.DRIVER), words, false);
        LinearLayout assignment = row();
        form.addView(assignment, new LinearLayout.LayoutParams(MATCH, WRAP));
        EditText plate = editorInput(editorHalf(assignment, true), "License plate", rideValue(0, RideField.PLATE),
            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS, false);
        Spinner service = editorChoice(editorHalf(assignment, false), "Service class", RIDE_CLASSES, rideClass(0));

        editorSection(form, "Pickup location");
        Spinner pickup = editorChoice(form, "Pickup location", PICKUP_OPTIONS, pickupOption());
        LinearLayout pickupPreset = editorPreset(form);
        LinearLayout cityPickupGroup = column();
        form.addView(cityPickupGroup, new LinearLayout.LayoutParams(MATCH, WRAP));
        String oldPickup = demoRide.getString("nycPickupAddress", "");
        String oldPickupName = demoRide.getString("nycPickupName", "");
        EditText pickupAddress = editorInput(cityPickupGroup, "Pickup address", oldPickup, addressType, true);
        LinearLayout airportFields = column();
        form.addView(airportFields, new LinearLayout.LayoutParams(MATCH, WRAP));
        EditText flight = editorInput(airportFields, "Flight number (optional)", rideValue(0, RideField.FLIGHT),
            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS, false);
        CheckBox meet = new CheckBox(this);
        meet.setText("Meet & greet pickup");
        meet.setChecked(demoRide.getBoolean("meetAndGreet", true));
        airportFields.addView(meet);

        editorSection(form, "Drop-off location");
        Spinner dropoff = editorChoice(form, "Drop-off location", DROPOFF_OPTIONS, dropoffOption());
        LinearLayout dropoffPreset = editorPreset(form);
        LinearLayout cityDropoffGroup = column();
        form.addView(cityDropoffGroup, new LinearLayout.LayoutParams(MATCH, WRAP));
        String oldDropoff = demoRide.getString("nycDropoffAddress", "");
        String oldDropoffName = demoRide.getString("nycDropoffName", "");
        EditText dropoffAddress = editorInput(cityDropoffGroup, "Drop-off address", oldDropoff, addressType, true);

        LinearLayout hourlyGroup = column();
        form.addView(hourlyGroup, new LinearLayout.LayoutParams(MATCH, WRAP));
        String[] durations = new String[24];
        for (int i = 0; i < durations.length; i++) durations[i] = DemoRideData.hoursLabel(i + 1);
        Spinner hours = editorChoice(hourlyGroup, "Ride duration", durations, hourlyHours() - 1);
        TextView included = text("Included distance: " + hourlyHours() * 40 + " km", 13, MUTED, false);
        included.setPadding(0, dp(4), 0, dp(5));
        hourlyGroup.addView(included);
        LinearLayout tripGroup = column();
        form.addView(tripGroup, new LinearLayout.LayoutParams(MATCH, WRAP));
        EditText tripDistance = editorInput(tripGroup, "Trip distance (km, optional)",
            demoRide.getString("tripDistanceKm", ""), InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL, false);

        editorSection(form, "Passenger information");
        EditText passenger = editorInput(form, "Passenger name", rideValue(0, RideField.PASSENGER), words, false);
        EditText phone = editorInput(form, "Passenger phone number", rideValue(0, RideField.PHONE), InputType.TYPE_CLASS_PHONE, false);

        editorSection(form, "Additional options");
        editorLabel(form, "Ride status");
        RadioGroup statusGroup = new RadioGroup(this);
        statusGroup.setOrientation(RadioGroup.VERTICAL);
        int[] statusIds = new int[RIDE_STATUSES.length];
        for (int i = 0; i < RIDE_STATUSES.length; i++) {
            RadioButton radio = new RadioButton(this);
            statusIds[i] = View.generateViewId();
            radio.setId(statusIds[i]);
            radio.setText(RIDE_STATUSES[i]);
            statusGroup.addView(radio, new RadioGroup.LayoutParams(MATCH, WRAP));
        }
        statusGroup.check(statusIds[rideStatus()]);
        form.addView(statusGroup);
        EditText notes = editorInput(form, "Ride notes (optional)", rideValue(0, RideField.NOTE),
            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, true);

        divider(form, 19, 12);
        TextView previewLabel = text("Ride card preview", 13, MUTED, true);
        form.addView(previewLabel);
        LinearLayout preview = column();
        preview.setPadding(0, dp(8), 0, dp(6));
        form.addView(preview, new LinearLayout.LayoutParams(MATCH, WRAP));
        Runnable refreshPreview = () -> {
            int from = pickup.getSelectedItemPosition();
            int to = dropoff.getSelectedItemPosition();
            if (from < 0 || to < 0 || service.getSelectedItemPosition() < 0) return;
            String fromLabel = from < 3 ? PICKUP_OPTIONS[from]
                : retainedName(fieldValue(pickupAddress), oldPickup, oldPickupName);
            String toLabel = to < 3 ? DROPOFF_OPTIONS[to] : to == 4
                ? DemoRideData.hoursLabel(hours.getSelectedItemPosition() + 1)
                : retainedName(fieldValue(dropoffAddress), oldDropoff, oldDropoffName);
            preview.removeAllViews();
            LinearLayout card = rideCard(time[0].format(RIDE_TIME), fromLabel.isEmpty() ? "Pickup address" : fromLabel,
                toLabel.isEmpty() ? "Drop-off address" : toLabel, fieldValue(driver).split(" ", 2)[0],
                fieldValue(plate), service.getSelectedItemPosition(), RIDE_STATUS_LABELS[selectedStatus(statusGroup, statusIds)]);
            card.setElevation(dp(1));
            preview.addView(card, new LinearLayout.LayoutParams(MATCH, WRAP));
        };
        TextWatcher previewWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable value) { refreshPreview.run(); }
        };
        for (TextView field : new TextView[] {pickupAddress, dropoffAddress, driver, plate, timePicker}) {
            field.addTextChangedListener(previewWatcher);
        }
        statusGroup.setOnCheckedChangeListener((group, checked) -> refreshPreview.run());
        service.setOnItemSelectedListener(onChoice(refreshPreview));

        // Only toggle visibility. Custom addresses and the hourly selection are independent drafts.
        Runnable refreshPickup = () -> {
            int mode = pickup.getSelectedItemPosition();
            boolean airport = mode >= 0 && mode < 3;
            pickupPreset.setVisibility(airport ? View.VISIBLE : View.GONE);
            airportFields.setVisibility(airport ? View.VISIBLE : View.GONE);
            originalGroup.setVisibility(airport ? View.VISIBLE : View.GONE);
            cityPickupGroup.setVisibility(airport ? View.GONE : View.VISIBLE);
            if (airport) showPreset(pickupPreset, AIRPORT_PICKUPS[mode][0], AIRPORT_PICKUPS[mode][2]);
            refreshPreview.run();
        };
        Runnable refreshDropoff = () -> {
            int mode = dropoff.getSelectedItemPosition();
            boolean airport = mode >= 0 && mode < 3;
            dropoffPreset.setVisibility(airport ? View.VISIBLE : View.GONE);
            cityDropoffGroup.setVisibility(mode == 3 ? View.VISIBLE : View.GONE);
            hourlyGroup.setVisibility(mode == 4 ? View.VISIBLE : View.GONE);
            tripGroup.setVisibility(mode == 4 ? View.GONE : View.VISIBLE);
            if (airport) showPreset(dropoffPreset, AIRPORT_DROPOFFS[mode][0], AIRPORT_DROPOFFS[mode][1]);
            refreshPreview.run();
        };
        pickup.setOnItemSelectedListener(onChoice(refreshPickup));
        dropoff.setOnItemSelectedListener(onChoice(refreshDropoff));
        hours.setOnItemSelectedListener(onChoice(() -> {
            included.setText("Included distance: " + ((hours.getSelectedItemPosition() + 1) * 40) + " km");
            refreshPreview.run();
        }));
        refreshPickup.run();
        refreshDropoff.run();

        form.setFocusableInTouchMode(true);
        form.requestFocus();
        AlertDialog editor = new AlertDialog.Builder(this).setTitle("Edit demo ride")
            .setView(scroll).setNegativeButton("Cancel", null).setPositiveButton("Save", null).create();
        editor.show();
        if (editor.getWindow() != null) {
            editor.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        }
        editor.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button -> {
            int from = pickup.getSelectedItemPosition();
            int to = dropoff.getSelectedItemPosition();
            int selectedHours = hours.getSelectedItemPosition() + 1;
            if (!requireField(booking, "Enter a booking number") || !requireField(driver, "Enter a driver name")
                || !requireField(plate, "Enter a license plate")) return;
            if (from == 3 && !requireField(pickupAddress, "Enter a pickup address")) return;
            if (to == 3 && !requireField(dropoffAddress, "Enter a drop-off address")) return;
            String distance = DemoRideData.distanceKm(fieldValue(tripDistance));
            if (to != 4 && distance == null) {
                tripDistance.requestFocus();
                tripDistance.setError("Enter a distance in kilometers");
                return;
            }
            if (!requireField(passenger, "Enter a passenger name")) return;

            String customFrom = fieldValue(pickupAddress);
            String customTo = fieldValue(dropoffAddress);
            String customFromName = retainedName(customFrom, oldPickup, oldPickupName);
            String customToName = retainedName(customTo, oldDropoff, oldDropoffName);
            String customInstructions = customFrom.equals(oldPickup)
                ? demoRide.getString("nycPickupInstructions", "") : "";
            String fromName = from < 3 ? AIRPORT_PICKUPS[from][0] : customFromName;
            String fromAddress = from < 3 ? AIRPORT_PICKUPS[from][1] : customFrom;
            String fromInstructions = from < 3 ? AIRPORT_PICKUPS[from][2] : customInstructions;
            String toName = to < 3 ? AIRPORT_DROPOFFS[to][0] : to == 3 ? customToName : "";
            String toAddress = to < 3 ? AIRPORT_DROPOFFS[to][1] : to == 3 ? customTo : "";
            int status = selectedStatus(statusGroup, statusIds);
            SharedPreferences.Editor changes = demoRide.edit()
                .putString(RideField.BOOKING.name(), fieldValue(booking))
                .putString(RideField.DATE.name(), date[0].toString())
                .putString(RideField.TIME.name(), time[0].toString())
                .putString(RideField.ORIGINAL_TIME.name(), original[0] == null ? "" : original[0].toString())
                .putString(RideField.DRIVER.name(), fieldValue(driver))
                .putString(RideField.PLATE.name(), fieldValue(plate))
                .putInt("serviceClass", service.getSelectedItemPosition())
                .putString("pickupOption", PICKUP_OPTIONS[from])
                .putString("dropoffOption", DROPOFF_OPTIONS[to])
                .putString("nycPickupAddress", customFrom)
                .putString("nycPickupName", customFromName)
                .putString("nycPickupInstructions", customInstructions)
                .putString("nycDropoffAddress", customTo)
                .putString("nycDropoffName", customToName)
                .putString(RideField.PICKUP.name(), fromName)
                .putString(RideField.ADDRESS.name(), fromAddress)
                .putString(RideField.INSTRUCTIONS.name(), fromInstructions)
                .putString(RideField.DROPOFF.name(), toName)
                .putString(RideField.DROPOFF_ADDRESS.name(), toAddress)
                .putInt("hourlyHours", selectedHours)
                .putString(RideField.DURATION.name(), DemoRideData.hoursLabel(selectedHours))
                .putString(RideField.DISTANCE.name(), to == 4 ? (selectedHours * 40) + " km" : distance.isEmpty() ? "" : distance + " km")
                .putString(RideField.FLIGHT.name(), fieldValue(flight))
                .putBoolean("meetAndGreet", meet.isChecked())
                .putString(RideField.PASSENGER.name(), fieldValue(passenger))
                .putString(RideField.PHONE.name(), fieldValue(phone))
                .putInt("rideStatus", status)
                .putBoolean("passengerOnBoard", status == 3)
                .putString(RideField.NOTE.name(), fieldValue(notes));
            if (distance != null) changes.putString("tripDistanceKm", distance);
            changes.apply();
            editor.dismiss();
            render();
        });
    }

    private AdapterView.OnItemSelectedListener onChoice(Runnable refresh) {
        return new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { refresh.run(); }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        };
    }
    private LinearLayout card(Offer offer, Runnable open) {
        LinearLayout card = column();
        card.setPadding(dp(16), dp(16), dp(16), dp(20));
        card.setBackground(touchBackground(WHITE, 17, 0));
        card.setOnClickListener(view -> open.run());

        LinearLayout heading = row();
        heading.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(heading, new LinearLayout.LayoutParams(MATCH, WRAP));
        TextView date = text(offer.time() + " · " + offer.listDate() + " ›", 16, INK, true);
        heading.addView(date, new LinearLayout.LayoutParams(0, WRAP, 1));
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(WRAP, WRAP);
        badgeParams.setMarginStart(dp(6));
        heading.addView(classBadge(offer), badgeParams);
        divider(card, 12, 12);

        line(card, "plane", offer.flight(), 16, INK, false, 7);
        line(card, "pickup", offer.pickup(), 16, INK, true, 0);
        line(card, "connector", "", 10, MUTED, false, 0);
        line(card, "dropoff", offer.dropoff(), 16, INK, true, 2);
        line(card, "", offer.address(), 14, MUTED, false, 16);
        line(card, "", offer.estimate(), 14, MUTED, false, offer.note().isEmpty() ? 0 : 9);
        if (!offer.note().isEmpty()) line(card, "quote", offer.note(), 16, INK, false, 0);

        FrameLayout payout = new FrameLayout(this);
        payout.setBackground(touchBackground(0xfff6f6f6, 30, Color.WHITE));
        payout.setElevation(dp(5));
        LinearLayout.LayoutParams payoutParams = new LinearLayout.LayoutParams(MATCH, dp(55));
        payoutParams.topMargin = dp(20);
        card.addView(payout, payoutParams);
        TextView amount = text(offer.payout(), 18, INK, true);
        amount.setGravity(Gravity.CENTER);
        amount.setPadding(dp(54), 0, dp(54), 0);
        amount.setAutoSizeTextTypeUniformWithConfiguration(12, 18, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
        payout.addView(amount, new FrameLayout.LayoutParams(MATCH, MATCH));
        View arrow = new Icon("arrow", Color.WHITE);
        arrow.setBackground(shape(BLUE, 28, 0xff81c6e7));
        FrameLayout.LayoutParams arrowParams = new FrameLayout.LayoutParams(dp(52), dp(52),
            Gravity.CENTER_VERTICAL | Gravity.START);
        arrowParams.setMarginStart(dp(2));
        payout.addView(arrow, arrowParams);
        payout.setContentDescription("View offer details, payout " + offer.payout());
        payout.setOnClickListener(view -> open.run());
        return card;
    }

    private void showDetails(int index) {
        detail = index;
        Offer offer = OFFERS[index];
        detailOverlay = new FrameLayout(this);
        detailOverlay.setBackgroundColor(0xad000000);
        detailOverlay.setElevation(dp(20));
        detailOverlay.setOnClickListener(view -> closeDetails());
        for (int child = 0; child < root.getChildCount(); child++) {
            root.getChildAt(child).setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }
        root.addView(detailOverlay, new FrameLayout.LayoutParams(MATCH, MATCH));

        LinearLayout panel = column();
        panel.setBackground(shape(WHITE, 30, 0));
        panel.setClickable(true);
        if (android.os.Build.VERSION.SDK_INT >= 28) {
            panel.setAccessibilityPaneTitle("Offer details");
        }
        int height = getResources().getConfiguration().screenHeightDp;
        FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(MATCH, MATCH, Gravity.TOP | Gravity.START);
        panelParams.setMargins(dp(21), dp(height < 480 ? 12 : 54), dp(21), dp(height < 480 ? 12 : 38));
        detailOverlay.addView(panel, panelParams);

        FrameLayout controls = new FrameLayout(this);
        panel.addView(controls, new LinearLayout.LayoutParams(MATCH, dp(height < 480 ? 58 : 78)));
        View close = new Icon("close", INK);
        close.setBackground(touchBackground(0xffeff2f4, 24, 0));
        close.setContentDescription("Close offer details");
        close.setOnClickListener(view -> closeDetails());
        FrameLayout.LayoutParams closeParams = new FrameLayout.LayoutParams(dp(42), dp(42), Gravity.TOP | Gravity.END);
        closeParams.topMargin = dp(15);
        closeParams.setMarginEnd(dp(15));
        controls.addView(close, closeParams);
        close.setFocusableInTouchMode(true);
        close.requestFocus();

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        panel.addView(scroll, new LinearLayout.LayoutParams(MATCH, 0, 1));
        LinearLayout content = column();
        content.setPadding(dp(23), 0, dp(23), dp(18));
        scroll.addView(content, new ScrollView.LayoutParams(MATCH, WRAP));

        content.addView(text(offer.time(), 16, INK, true));
        TextView date = text(offer.detailDate(), 16, INK, false);
        date.setPadding(0, dp(3), 0, 0);
        content.addView(date);
        divider(content, 14, 12);
        addStop(content, offer.pickup(), offer.pickupAddress(), true);
        addStop(content, offer.dropoff(), offer.address(), false);

        TextView estimate = text(offer.estimate(), 14, MUTED, false);
        estimate.setPadding(dp(30), dp(21), 0, 0);
        content.addView(estimate);
        if (!offer.flight().isEmpty()) {
            TextView flight = text("Flight " + offer.flight(), 14, MUTED, false);
            flight.setPadding(dp(30), dp(12), 0, 0);
            content.addView(flight);
        }
        if (!offer.note().isEmpty()) {
            TextView note = text(offer.note(), 14, MUTED, false);
            note.setPadding(dp(30), dp(8), 0, 0);
            content.addView(note);
        }

        LinearLayout footer = column();
        footer.setPadding(dp(23), 0, dp(23), dp(15));
        panel.addView(footer, new LinearLayout.LayoutParams(MATCH, WRAP));
        divider(footer, 0, 14);
        LinearLayout actions = row();
        actions.setGravity(Gravity.CENTER_VERTICAL);
        footer.addView(actions, new LinearLayout.LayoutParams(MATCH, WRAP));

        LinearLayout summary = column();
        actions.addView(summary, new LinearLayout.LayoutParams(0, WRAP, 1));
        summary.addView(text(offer.payout(), 20, INK, true));
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(WRAP, WRAP);
        badgeParams.topMargin = dp(8);
        summary.addView(classBadge(offer), badgeParams);

        Button accept = new Button(this);
        accept.setText("Accept");
        accept.setTextColor(Color.WHITE);
        accept.setTextSize(16);
        accept.setAllCaps(false);
        accept.setIncludeFontPadding(false);
        accept.setStateListAnimator(null);
        accept.setGravity(Gravity.CENTER);
        accept.setPadding(dp(16), dp(9), dp(16), dp(9));
        accept.setMinHeight(dp(44));
        accept.setBackground(touchBackground(0xff0d61b9, 26, 0));
        accept.setOnClickListener(view -> new AlertDialog.Builder(this)
            .setTitle("Demo offer")
            .setMessage("Accept is shown for training. This offer stays in your list.")
            .setPositiveButton("OK", null)
            .show());
        actions.addView(accept, new LinearLayout.LayoutParams(WRAP, WRAP));
    }

    private void closeDetails() {
        root.removeView(detailOverlay);
        detailOverlay = null;
        detail = -1;
        for (int child = 0; child < root.getChildCount(); child++) {
            root.getChildAt(child).setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        }
    }

    private void addStop(LinearLayout content, String name, String address, boolean pickup) {
        LinearLayout stop = row();
        content.addView(stop, new LinearLayout.LayoutParams(MATCH, WRAP));
        View marker = new View(this) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas canvas) {
                float x = dp(9);
                paint.setColor(0xffc2c4c6);
                paint.setStrokeWidth(dp(1));
                if (pickup) canvas.drawLine(x, dp(19), x, getHeight(), paint);
                paint.setColor(0xff0d61b9);
                paint.setStyle(pickup ? Paint.Style.STROKE : Paint.Style.FILL);
                canvas.drawCircle(x, dp(10), dp(1.8f), paint);
                paint.setStyle(Paint.Style.FILL);
            }
        };
        stop.addView(marker, new LinearLayout.LayoutParams(dp(30), MATCH));

        LinearLayout labels = column();
        labels.setPadding(0, 0, dp(6), dp(pickup ? 14 : 0));
        stop.addView(labels, new LinearLayout.LayoutParams(0, WRAP, 1));
        labels.addView(text(name, 16, INK, true));
        TextView street = text(address, 14, MUTED, false);
        street.setPadding(0, dp(4), 0, 0);
        street.setLineSpacing(dp(3), 1);
        labels.addView(street);

        stop.addView(new Icon("chevron", INK), new LinearLayout.LayoutParams(dp(23), dp(23)));
        stop.setBackground(touchBackground(Color.TRANSPARENT, 8, 0));
        stop.setOnClickListener(view -> showMapPicker(address));
    }

    private void showMapPicker(String address) {
        Uri googleDirections = Uri.parse("https://www.google.com/maps/dir/").buildUpon()
            .appendQueryParameter("api", "1")
            .appendQueryParameter("destination", address)
            .appendQueryParameter("travelmode", "driving")
            .appendQueryParameter("dir_action", "navigate")
            .build();
        Intent google = new Intent(Intent.ACTION_VIEW, googleDirections)
            .setPackage("com.google.android.apps.maps");
        Uri wazeLink = Uri.parse("https://waze.com/ul").buildUpon()
            .appendQueryParameter("q", address)
            .appendQueryParameter("navigate", "yes")
            .build();
        Intent waze = new Intent(Intent.ACTION_VIEW, wazeLink).setPackage("com.waze");
        if (waze.resolveActivity(getPackageManager()) == null) {
            waze.setData(Uri.parse("waze://?" + wazeLink.getEncodedQuery()));
        }

        Dialog picker = new Dialog(this);
        picker.requestWindowFeature(Window.FEATURE_NO_TITLE);
        ScrollView scroll = new ScrollView(this);
        LinearLayout sheet = column();
        sheet.setPadding(dp(20), dp(20), dp(20), dp(12));
        scroll.addView(sheet, new ScrollView.LayoutParams(MATCH, WRAP));
        picker.setContentView(scroll);

        sheet.addView(text("Open with", 20, INK, true));
        TextView destination = text(address, 14, MUTED, false);
        destination.setPadding(0, dp(7), 0, dp(12));
        sheet.addView(destination);
        if (!addMapOption(sheet, picker, "Google Maps", google)) {
            addMapOption(sheet, picker, "Google Maps (web)", new Intent(Intent.ACTION_VIEW, googleDirections));
        }
        addMapOption(sheet, picker, "Waze", waze);
        if (sheet.getChildCount() == 2) {
            TextView unavailable = text("Install Google Maps or Waze to get directions.", 14, MUTED, false);
            unavailable.setPadding(0, dp(8), 0, dp(8));
            sheet.addView(unavailable);
        }

        Button cancel = new Button(this);
        cancel.setText("Cancel");
        cancel.setAllCaps(false);
        cancel.setOnClickListener(view -> picker.dismiss());
        sheet.addView(cancel, new LinearLayout.LayoutParams(MATCH, WRAP));

        Window window = picker.getWindow();
        window.setBackgroundDrawable(new InsetDrawable(shape(WHITE, 26, 0),
            dp(10), 0, dp(10), dp(8)));
        window.setGravity(Gravity.BOTTOM);
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setDimAmount(0.55f);
        picker.show();
        window.setLayout(MATCH, WRAP);
    }

    private boolean addMapOption(LinearLayout sheet, Dialog picker, String label, Intent intent) {
        PackageManager manager = getPackageManager();
        ResolveInfo handler = manager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY);
        if (handler == null) return false;

        LinearLayout option = row();
        option.setGravity(Gravity.CENTER_VERTICAL);
        option.setMinimumHeight(dp(54));
        option.setPadding(dp(8), dp(6), dp(8), dp(6));
        option.setBackground(touchBackground(Color.TRANSPARENT, 14, 0));
        ImageView icon = new ImageView(this);
        icon.setImageDrawable(handler.loadIcon(manager));
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(32), dp(32));
        iconParams.setMarginEnd(dp(14));
        option.addView(icon, iconParams);
        option.addView(text(label, 16, INK, true), new LinearLayout.LayoutParams(0, WRAP, 1));
        option.addView(new Icon("chevron", INK), new LinearLayout.LayoutParams(dp(24), dp(24)));
        option.setContentDescription(label);
        option.setOnClickListener(view -> {
            try {
                startActivity(intent);
                picker.dismiss();
            } catch (ActivityNotFoundException | SecurityException unavailable) {
                new AlertDialog.Builder(this)
                    .setMessage("This map app is unavailable. Choose another option.")
                    .setPositiveButton("OK", null).show();
            }
        });
        sheet.addView(option, new LinearLayout.LayoutParams(MATCH, WRAP));
        return true;
    }

    private TextView classBadge(Offer offer) {
        TextView badge = text(CLASSES[offer.vehicle()], 12, INK, false);
        badge.setPadding(dp(8), dp(3), dp(8), dp(4));
        badge.setBackground(shape(offer.vehicle() == 0 ? 0xffc3d8ec : 0xfff8d4d6, 4, 0));
        return badge;
    }

    private void divider(LinearLayout parent, int top, int bottom) {
        View rule = new View(this);
        rule.setBackgroundColor(DIVIDER);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(MATCH, dp(1));
        params.topMargin = dp(top);
        params.bottomMargin = dp(bottom);
        parent.addView(rule, params);
    }

    private void line(LinearLayout card, String symbol, String value, int size, int color,
                      boolean bold, int bottom) {
        LinearLayout row = row();
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(MATCH, WRAP);
        rowParams.bottomMargin = dp(bottom);
        card.addView(row, rowParams);
        View icon = new Icon(symbol, symbol.equals("pickup") ? INK : symbol.equals("dropoff") ? BLUE : MUTED);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(20), dp(symbol.equals("connector") ? 12 : 21));
        iconParams.setMarginEnd(dp(12));
        row.addView(icon, iconParams);
        if (!value.isEmpty()) row.addView(text(value, size, color, bold), new LinearLayout.LayoutParams(0, WRAP, 1));
    }

    private void navigation() {
        LinearLayout nav = row();
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(dp(3), dp(3), dp(3), dp(3));
        GradientDrawable background = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
            new int[] {0xffeeeeee, 0xffe3e3e3});
        background.setCornerRadius(dp(28));
        background.setStroke(dp(1), 0xffe6e6e6);
        nav.setBackground(background);
        nav.setElevation(dp(4));
        int available = getResources().getDisplayMetrics().widthPixels - dp(52);
        int width = Math.min(dp(420), available);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(width, dp(48),
            Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        params.bottomMargin = dp(14);
        root.addView(nav, params);
        for (int index = 0; index < TABS.length; index++) {
            int selection = index;
            int color = tab == index ? RIDE_BLUE : INK;
            LinearLayout item = column();
            item.setGravity(Gravity.CENTER);
            item.setBackground(touchBackground(tab == index ? TAB_SELECTED : Color.TRANSPARENT, 26, 0));
            item.setContentDescription(TABS[index]);
            item.setSelected(tab == index);
            nav.addView(item, new LinearLayout.LayoutParams(0, MATCH, 1));
            item.addView(new Icon(TAB_ICONS[index], color), new LinearLayout.LayoutParams(dp(24), dp(24)));
            TextView label = text(TABS[index], 11, color, true);
            label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(WRAP, WRAP);
            item.addView(label, labelParams);
            item.setOnClickListener(view -> {
                if (selection == tab) return;
                rememberScroll();
                tab = selection;
                render();
            });
        }
    }

    private void showFilter(String[] classes, boolean[] selected, String sampleKey, String sampleLabel) {
        String[] options = Arrays.copyOf(classes, classes.length + 1);
        options[classes.length] = sampleLabel;
        boolean[] draft = Arrays.copyOf(selected, options.length);
        draft[classes.length] = demoDisplay.getBoolean(sampleKey, false);
        new AlertDialog.Builder(this)
            .setTitle("Service class")
            .setMultiChoiceItems(options, draft, (dialog, which, checked) -> draft[which] = checked)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Apply", (dialog, which) -> {
                System.arraycopy(draft, 0, selected, 0, selected.length);
                demoDisplay.edit().putBoolean(sampleKey, draft[classes.length]).apply();
                if (tab == 0) scrollY = 0;
                render();
            }).show();
    }

    private LinearLayout row() {
        return new LinearLayout(this);
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView label = new TextView(this);
        label.setText(value);
        label.setTextColor(color);
        label.setTextSize(size);
        label.setIncludeFontPadding(false);
        label.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        return label;
    }

    private int dp(float size) {
        return Math.round(size * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable shape(int color, int radius, int stroke) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(radius));
        if (stroke != 0) background.setStroke(dp(1), stroke);
        return background;
    }

    private RippleDrawable touchBackground(int color, int radius, int stroke) {
        return new RippleDrawable(ColorStateList.valueOf(0x170d243d), shape(color, radius, stroke),
            shape(Color.WHITE, radius, 0));
    }

    private class Icon extends View {
        private final String symbol;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int sizeDp;

        Icon(String symbol, int color) {
            this(symbol, color, 24);
        }

        Icon(String symbol, int color, int sizeDp) {
            super(MainActivity.this);
            this.sizeDp = sizeDp;
            this.symbol = symbol;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeWidth(1.7f);
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float size = Math.min(dp(sizeDp), Math.min(getWidth(), getHeight()));
            canvas.save();
            canvas.translate((getWidth() - size) / 2, (getHeight() - size) / 2);
            canvas.scale(size / 24, size / 24);
            switch (symbol) {
                case "filter" -> {
                    canvas.drawLine(2, 7, 22, 7, paint);
                    canvas.drawLine(4, 12, 20, 12, paint);
                    canvas.drawLine(7, 17, 17, 17, paint);
                }
                case "plane" -> path(canvas, 12, 2, 13.5f, 3, 13.5f, 9, 21, 14, 21, 16, 13.5f, 14,
                    13.5f, 18, 16, 20, 16, 21, 12, 20, 8, 21, 8, 20, 10.5f, 18, 10.5f, 14, 3, 16,
                    3, 14, 10.5f, 9, 10.5f, 3, 12, 2);
                case "ride-pickup" -> canvas.drawCircle(12, 12, 3.3f, paint);
                case "ride-duration" -> {
                    paint.setStyle(Paint.Style.FILL);
                    canvas.drawCircle(12, 12, 3.9f, paint);
                    paint.setStyle(Paint.Style.STROKE);
                }
                case "pickup", "dropoff" -> {
                    paint.setStyle(Paint.Style.FILL);
                    canvas.drawCircle(12, 11, 2.35f, paint);
                    paint.setStyle(Paint.Style.STROKE);
                }
                case "connector" -> {
                    paint.setStrokeWidth(1);
                    canvas.drawLine(12, 3, 12, 21, paint);
                    paint.setStrokeWidth(1.7f);
                }
                case "quote" -> {
                    canvas.drawLine(6, 8, 6, 13, paint);
                    path(canvas, 9, 8, 9, 13, 6, 17);
                    canvas.drawLine(14, 8, 14, 13, paint);
                    path(canvas, 17, 8, 17, 13, 14, 17);
                }
                case "arrow" -> {
                    canvas.drawLine(4, 12, 20, 12, paint);
                    path(canvas, 12, 4, 20, 12, 12, 20);
                }
                case "back" -> path(canvas, 15, 5, 8, 12, 15, 19);
                case "help" -> {
                    canvas.drawArc(7, 3, 17, 13, 175, 225, false, paint);
                    path(canvas, 15, 12, 12, 15, 12, 16);
                    canvas.drawPoint(12, 20, paint);
                }
                case "clock", "info" -> {
                    canvas.drawCircle(12, 12, 9, paint);
                    if (symbol.equals("clock")) path(canvas, 12, 6, 12, 12, 17, 12);
                    else {
                        canvas.drawPoint(12, 8, paint);
                        canvas.drawLine(12, 11, 12, 16, paint);
                    }
                }
                case "sign" -> canvas.drawRoundRect(3, 5, 21, 19, 2, 2, paint);
                case "message" -> {
                    path(canvas, 4, 5, 20, 5, 20, 16, 9, 16, 4, 20, 4, 5);
                    canvas.drawLine(8, 9, 16, 9, paint);
                    canvas.drawLine(8, 12, 14, 12, paint);
                }
                case "phone" -> path(canvas, 4, 4, 9, 4, 11, 9, 8, 11, 13, 16, 16, 13,
                    21, 15, 21, 20, 17, 21, 10, 18, 5, 13, 3, 7, 4, 4);
                case "bell" -> {
                    path(canvas, 3, 18, 5, 15, 6, 8, 8, 5, 12, 4, 16, 5, 18, 8, 19, 15, 21, 18, 3, 18);
                    canvas.drawArc(9, 17, 15, 22, 10, 160, false, paint);
                }
                case "star" -> path(canvas, 12, 2, 15, 8, 22, 9, 17, 14, 18, 21, 12, 18,
                    6, 21, 7, 14, 2, 9, 9, 8, 12, 2);
                case "flame" -> {
                    path(canvas, 12, 2, 17, 7, 20, 12, 19, 17, 16, 20, 12, 21, 8, 20,
                        5, 17, 4, 13, 6, 8, 12, 2);
                    path(canvas, 10, 19, 8, 16, 9, 12, 12, 8, 12, 13, 15, 12, 16, 16, 14, 20);
                }
                case "document" -> {
                    path(canvas, 5, 2, 15, 2, 20, 7, 20, 22, 5, 22, 5, 2);
                    path(canvas, 15, 2, 15, 7, 20, 7);
                    canvas.drawLine(8, 11, 16, 11, paint);
                    canvas.drawLine(8, 15, 13, 15, paint);
                    canvas.drawLine(8, 18, 16, 18, paint);
                }
                case "shield" -> path(canvas, 4, 5, 12, 3, 20, 5, 18, 17, 16, 20, 12, 21,
                    8, 20, 6, 17, 4, 5);
                case "feedback" -> {
                    canvas.drawCircle(9, 7, 3, paint);
                    canvas.drawArc(3, 11, 15, 23, 180, 110, false, paint);
                    path(canvas, 14, 14, 16, 13, 18, 15, 20, 13, 22, 14, 22, 17, 18, 21, 14, 17, 14, 14);
                }
                case "chat" -> {
                    canvas.drawArc(5, 3, 22, 19, 175, 265, false, paint);
                    path(canvas, 20, 15, 21, 19, 17, 18);
                    canvas.drawArc(2, 12, 13, 22, 155, 325, false, paint);
                    path(canvas, 3, 18, 2, 22, 6, 21);
                }
                case "appearance" -> {
                    canvas.drawRoundRect(3, 3, 21, 21, 1, 1, paint);
                    canvas.drawCircle(12, 12, 4.5f, paint);
                    canvas.drawArc(8, 8, 16, 16, -90, 180, true, paint);
                }
                case "logout" -> {
                    path(canvas, 18, 6, 18, 3, 5, 3, 5, 21, 18, 21, 18, 18);
                    path(canvas, 10, 12, 21, 12);
                    path(canvas, 17, 8, 21, 12, 17, 16);
                }
                case "chevron" -> path(canvas, 9, 5, 16, 12, 9, 19);
                case "close" -> {
                    canvas.drawLine(7, 7, 17, 17, paint);
                    canvas.drawLine(17, 7, 7, 17, paint);
                }
                case "bag" -> {
                    path(canvas, 5, 8, 19, 8, 21, 20, 20, 21, 4, 21, 3, 20, 5, 8);
                    canvas.drawArc(10, 3, 14, 7, 180, 180, false, paint);
                }
                case "car" -> {
                    path(canvas, 3, 19, 3, 10, 6, 4, 18, 4, 21, 10, 21, 19, 3, 19);
                    canvas.drawLine(8, 10, 16, 10, paint);
                    canvas.drawLine(6, 15, 7, 15, paint);
                    canvas.drawLine(17, 15, 18, 15, paint);
                    path(canvas, 3, 19, 3, 21, 7, 21, 7, 19);
                    path(canvas, 17, 19, 17, 21, 21, 21, 21, 19);
                }
                case "chauffeurs" -> {
                    canvas.drawCircle(9, 8, 3.5f, paint);
                    canvas.drawArc(2, 12, 16, 26, 180, 180, false, paint);
                    canvas.drawArc(13, 4, 20, 11, 245, 220, false, paint);
                    canvas.drawArc(12, 11, 23, 23, 270, 90, false, paint);
                }
                case "person" -> {
                    canvas.drawCircle(12, 8, 4, paint);
                    canvas.drawArc(5, 12, 19, 26, 180, 180, false, paint);
                }
                default -> { }
            }
            canvas.restore();
        }

        private void path(Canvas canvas, float... coordinates) {
            Path path = new Path();
            path.moveTo(coordinates[0], coordinates[1]);
            for (int index = 2; index < coordinates.length; index += 2) {
                path.lineTo(coordinates[index], coordinates[index + 1]);
            }
            canvas.drawPath(path, paint);
        }
    }
}
