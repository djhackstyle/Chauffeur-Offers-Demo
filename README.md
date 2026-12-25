# Chauffeur Offers Demo

Version 0.14 uses a shared Android-style tab bar and updates the Offers, Upcoming Rides, and You layouts. It includes the custom chauffeur launcher icon, demo offers and the editable upcoming ride on app open, refreshed demo times, airport and hourly route selectors, and passenger dialer actions.

Version 0.11 adds the full-screen landscape Pickup sign. Open a ride and tap **Pickup sign** to show the current passenger name in uppercase on a light blue background. The sign keeps the screen awake. Use Android Back to return to the ride.

Version 0.10 adds a shared Past rides editor. In **Rides → Past**, press and hold the selected **Past** tab, tap **Edit**, enter a driver name and a license plate, and tap **Save**. The saved values appear on every Past card. Past cards themselves are read-only. On upgrade from v0.9, the newest card with a saved assignment supplies the starting values.

Sample pickup times refresh when the tab opens or the app returns from the background. Trips group by the resulting local dates, newest first.

The local profile editor is available from the You tab. In You, tap the bell, choose **Edit profile**, and tap **Save** after editing the driver name, 90-day rating, or 5-star streak. The profile and rating cards update immediately. Changes stay on the device. The account menu rows open informational dialogs.

Ride Details is available from the Rides tab. In **Rides → Upcoming**, tap a card to view its booking, pickup, passenger, and notes. Tap the pickup to choose a map app or tap **Pickup sign** to display the sample passenger name.

To edit the active training ride, open Julian's ride and tap **? → Edit demo ride**. Changes update the ride card and details and are saved on the device. Pickup and drop-off selectors include JFK, EWR, LGA, NYC, and Hourly. Airport templates use fixed details; NYC addresses remain editable, and Hourly uses the duration field without a drop-off address. Date uses YYYY-MM-DD, and pickup times use 24-hour HH:mm. Enter a passenger phone number to open the device dialer from either contact button.

The Upcoming Rides filter chooses a service class.

Offer Details includes a map picker. Open an offer and tap the pickup or drop-off address. Choose Google Maps or Waze if installed. The selected app receives that stop as the destination and calculates directions from your current location. It may show a route preview or ask you to confirm the match. Google Maps on the web is available when the app is missing and a browser can handle the link. Use Android Back to return to the offer.

The Offers list and details run offline. The selected map app handles location, traffic, and routing. Accept displays a demo message.

Use the filter to choose which service classes appear. Turn off both classes to see the empty state. The app uses fictional trip details, works offline, and requests no permissions.

## Build the APK on GitHub

1. Extract the ZIP. Commit its contents at the root of your GitHub repository, including `.github/workflows/build-apk.yml`.
2. Open **Actions → Build Android APK**. A push triggers a build. You can also select **Run workflow**.
3. Open the successful run and download the **Chauffeur-Offers-Demo** artifact. Extract its `app-debug.apk` and install it on Android 8.0 or later.

For a local build, use JDK 17, Gradle 8.9, and Android SDK platform 35 with build tools 35.0.0. Run `gradle :app:assembleDebug` from the project root.
