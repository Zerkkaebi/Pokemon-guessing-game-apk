package com.firebase.jurolan_pokemon;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private ImageView pokemonImage;
    private TextView loadingText, resultText, scoreText, roundText;
    private Button nextButton, playAgainButton;
    private List<Button> answerButtons;

    private PokeApiService apiService;
    private final Random random = new Random();

    private int score = 0;
    private int currentRound = 1;
    private final int MAX_ROUNDS = 5;
    private String correctPokemonName;
    private boolean answered = false;
    private boolean gameOver = false;

    private MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupRetrofit();
        setupButtonListeners();
        updateRoundDisplay();
        loadRandomPokemon();
        startMusic();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void initializeViews() {
        pokemonImage = findViewById(R.id.pokemon_image);
        loadingText = findViewById(R.id.loading_text);
        resultText = findViewById(R.id.result_text);
        scoreText = findViewById(R.id.score_text);
        roundText = findViewById(R.id.round_text);
        nextButton = findViewById(R.id.next_button);
        playAgainButton = findViewById(R.id.play_again_button);

        answerButtons = new ArrayList<>();
        answerButtons.add(findViewById(R.id.answer_button_1));
        answerButtons.add(findViewById(R.id.answer_button_2));
        answerButtons.add(findViewById(R.id.answer_button_3));
        answerButtons.add(findViewById(R.id.answer_button_4));
    }

    private void setupRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://pokeapi.co/api/v2/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(PokeApiService.class);
    }

    private void setupButtonListeners() {
        for (Button button : answerButtons) {
            button.setOnClickListener(this::onAnswerButtonClick);
        }

        nextButton.setOnClickListener(v -> nextRound());
        playAgainButton.setOnClickListener(v -> resetGame());
    }

    private void startMusic() {
        try {
            mediaPlayer = MediaPlayer.create(this, R.raw.pokemon_music);
            if (mediaPlayer != null) {
                mediaPlayer.setLooping(true);
                mediaPlayer.start();
            }
        } catch (Exception e) {
            // Log error or ignore if music file is missing
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
            mediaPlayer.start();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    private void onAnswerButtonClick(View view) {
        if (answered || gameOver) return;

        Button clickedButton = (Button) view;
        String selectedAnswer = clickedButton.getText().toString().toLowerCase();

        answered = true;

        if (selectedAnswer.equalsIgnoreCase(correctPokemonName)) {
            resultText.setText("CORRECT! IT'S " + correctPokemonName.toUpperCase());
            score++;
            scoreText.setText("Score: " + score);
        } else {
            resultText.setText("WRONG! IT WAS " + correctPokemonName.toUpperCase());
        }

        if (currentRound >= MAX_ROUNDS) {
            gameOver = true;
            resultText.setText("GAME OVER! FINAL: " + score + "/" + MAX_ROUNDS);
            nextButton.setVisibility(View.GONE);
            playAgainButton.setVisibility(View.VISIBLE);
        } else {
            nextButton.setEnabled(true);
        }

        for (Button button : answerButtons) {
            button.setEnabled(false);
        }
    }

    private void loadRandomPokemon() {
        answered = false;
        resultText.setText("IDENTIFYING...");
        nextButton.setEnabled(false);
        pokemonImage.setVisibility(View.GONE);
        loadingText.setVisibility(View.VISIBLE);

        for (Button button : answerButtons) {
            button.setEnabled(true);
            button.setText("...");
        }

        int randomId = random.nextInt(151) + 1;

        Call<Pokemon> call = apiService.getPokemon(randomId);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<Pokemon> call, @NonNull Response<Pokemon> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Pokemon pokemon = response.body();
                    correctPokemonName = pokemon.getName();
                    loadPokemonImage(pokemon);
                    setupAnswerChoices();
                } else {
                    showError("DATA ERROR");
                }
            }

            @Override
            public void onFailure(@NonNull Call<Pokemon> call, @NonNull Throwable t) {
                showError("CONNECTION LOST");
            }
        });
    }

    private void loadPokemonImage(Pokemon pokemon) {
        String imageUrl = null;
        if (pokemon.getSprites() != null &&
            pokemon.getSprites().getOther() != null &&
            pokemon.getSprites().getOther().getOfficial_artwork() != null) {
            imageUrl = pokemon.getSprites().getOther().getOfficial_artwork().getFront_default();
        }

        if (imageUrl == null || imageUrl.isEmpty()) {
            if (pokemon.getSprites() != null) {
                imageUrl = pokemon.getSprites().getFront_default();
            }
        }

        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(this)
                    .load(imageUrl)
                    .into(pokemonImage);
        }

        loadingText.setVisibility(View.GONE);
        pokemonImage.setVisibility(View.VISIBLE);
        resultText.setText("WHO'S THAT POKÉMON?");
    }

    private void setupAnswerChoices() {
        List<String> allNames = PokemonNames.getShuffledNames();
        List<String> choices = new ArrayList<>();
        choices.add(correctPokemonName);

        for (String name : allNames) {
            if (!name.equalsIgnoreCase(correctPokemonName) && choices.size() < 4) {
                choices.add(name);
            }
        }

        Collections.shuffle(choices);

        for (int i = 0; i < answerButtons.size(); i++) {
            answerButtons.get(i).setText(choices.get(i).toUpperCase());
        }
    }

    private void showError(String message) {
        loadingText.setVisibility(View.GONE);
        resultText.setText(message);
        for (Button button : answerButtons) {
            button.setText("ERR");
            button.setEnabled(false);
        }
        nextButton.setEnabled(true);
    }

    private void nextRound() {
        currentRound++;
        updateRoundDisplay();
        loadRandomPokemon();
    }

    private void resetGame() {
        score = 0;
        currentRound = 1;
        gameOver = false;
        scoreText.setText("Score: 0");
        updateRoundDisplay();
        nextButton.setVisibility(View.VISIBLE);
        playAgainButton.setVisibility(View.GONE);
        loadRandomPokemon();
    }

    private void updateRoundDisplay() {
        roundText.setText("Round: " + currentRound + " / " + MAX_ROUNDS);
    }
}
