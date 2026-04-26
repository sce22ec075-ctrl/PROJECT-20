# Mane-Kelsa (Digital Naka)

Hyper-local Android app for domestic workers and gardeners to publish daily availability in Kannada.

## Features Implemented

- Worker profile: name, skill, phone, photo URL, daily rate, area.
- Availability toggle: instantly synced via Firebase Realtime Database.
- Direct calling: uses `ACTION_DIAL`.
- Trust score: local employers can tap `👍`.
- Worker list sorted by nearest matching street/area.
- Kannada-first UI text in `values` and `values-kn`.

## Firebase Data Structure

```json
{
  "workers": {
    "worker_001": {
      "id": "worker_001",
      "name": "ಸವಿ",
      "phone": "+919999999999",
      "skill": "ಸ್ವಚ್ಛತೆ",
      "photoUrl": "",
      "dailyRate": 700,
      "area": "ಕೋಲಾರ ರಸ್ತೆ",
      "isAvailableToday": true,
      "thumbsUpCount": 12,
      "updatedAt": 1761450000000
    }
  }
}
```

## Suggested Firebase Rules (Student Demo)

```json
{
  "rules": {
    ".read": true,
    ".write": true,
    "workers": {
      "$workerId": {
        ".indexOn": ["area", "isAvailableToday", "updatedAt"]
      }
    }
  }
}
```

Use stricter authenticated rules in production.

## How To Run

1. Create Firebase project and enable Realtime Database.
2. Add `google-services.json` inside:
   `app/src/main/google-services.json`
3. Open folder `ManeKelsa` in Android Studio.
4. Sync Gradle and run on device/emulator (Android 7+).

## Assignment Mapping

- Real-time availability updates: `WorkerRepository.observeWorkers` listener.
- Nearest street/area ordering: `sortByNearestArea` in repository.
- Kannada localization: all UI labels in resource files.
