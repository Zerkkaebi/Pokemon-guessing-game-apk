# PokéDex Match: Pokémon Guessing Game

An Android app that implements a Pokémon guessing game using the PokéAPI.

## Features

- **Pokémon Guessing Game**: Test your knowledge by guessing Pokémon names from images
- **5-Round Challenge**: Play through 5 rounds and track your score
- **Random Pokémon**: Uses PokéAPI to fetch random Pokémon (IDs 1-151)
- **Multiple Choice**: Four answer options with one correct answer
- **Image Display**: Shows official Pokémon artwork or fallback sprites
- **Score Tracking**: Keep track of correct answers
- **Round Counter**: Shows current round out of 5
- **Play Again**: Restart the game after completion
- **Error Handling**: Graceful handling of network issues

## Requirements Met

- ✅ Android Studio project
- ✅ Java implementation
- ✅ PokéAPI integration
- ✅ Retrofit for HTTP requests
- ✅ JSON parsing with Gson
- ✅ Image loading with Glide
- ✅ Internet permission
- ✅ Main game screen with all required elements
- ✅ Student name and section code display
- ✅ Random Pokémon loading (IDs 1-151)
- ✅ Four answer buttons
- ✅ Score and result display
- ✅ Next Pokémon button
- ✅ API error handling
- ✅ Image fallback (official artwork → front_default)

## Technical Details

### Dependencies
- Retrofit 2.9.0: For API calls
- Gson: For JSON parsing
- Glide 4.16.0: For image loading
- AndroidX libraries: For modern Android components

### API Usage
- Base URL: https://pokeapi.co/api/v2/
- Endpoint: pokemon/{id} (IDs 1-151)
- Fetches: name, sprites (official artwork preferred, fallback to front_default)

### Architecture
- **MainActivity.java**: Main game logic and UI handling
- **Pokemon.java**: Model class for API response
- **PokeApiService.java**: Retrofit API interface
- **PokemonNames.java**: Utility class with Pokémon name array

## How to Build

1. Open the project in Android Studio
2. Sync Gradle files
3. Build → Make Project
4. Run on device/emulator

## Usage

1. Launch the app
2. View the Pokémon image
3. Select one of the four answer options
4. See if your answer is correct
5. Click "Next Pokémon" to continue
6. Play through 5 rounds
7. Click "Play Again" to restart

## Student Information

- **Name**: Mark Niño P. Jurolan
- **Section**: BSIT-3A

## Notes

- Requires internet connection for API calls
- Uses only Generation 1 Pokémon (IDs 1-151) for simplicity
- Images load asynchronously with Glide
- Network operations run on background threads
- Clean error handling for API failures