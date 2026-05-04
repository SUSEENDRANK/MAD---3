package com.example.mymusic;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private Button playPauseButton, nextButton, prevButton;
    private TextView songTitle, songArtist;
    private SeekBar seekBar;
    private MediaPlayer mediaPlayer;
    private ArrayList<Integer> songList = new ArrayList<>();
    private int currentSongIndex = 0;
    private Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        playPauseButton = findViewById(R.id.play_pause_button);
        nextButton = findViewById(R.id.next_button);
        prevButton = findViewById(R.id.prev_button);
        songTitle = findViewById(R.id.song_title);
        songArtist = findViewById(R.id.song_artist);
        seekBar = findViewById(R.id.seek_bar);

        // Add your songs to the raw folder and then to the list
        songList.add(R.raw.sample_song); // Replace with your actual song files

        mediaPlayer = MediaPlayer.create(this, songList.get(currentSongIndex));
        songTitle.setText(R.string.song_title_placeholder);
        songArtist.setText(R.string.song_artist_placeholder);

        playPauseButton.setOnClickListener(v -> {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                playPauseButton.setText(R.string.play);
            } else {
                mediaPlayer.start();
                playPauseButton.setText(R.string.pause);
                updateSeekBar();
            }
        });

        nextButton.setOnClickListener(v -> {
            playNextSong();
        });

        prevButton.setOnClickListener(v -> {
            playPreviousSong();
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    mediaPlayer.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });
    }

    private void playNextSong() {
        currentSongIndex = (currentSongIndex + 1) % songList.size();
        playSong();
    }

    private void playPreviousSong() {
        currentSongIndex = (currentSongIndex - 1 + songList.size()) % songList.size();
        playSong();
    }

    private void playSong() {
        mediaPlayer.release();
        mediaPlayer = MediaPlayer.create(this, songList.get(currentSongIndex));
        // Update song title and artist here
        mediaPlayer.start();
        playPauseButton.setText(R.string.pause);
        updateSeekBar();
    }

    private void updateSeekBar() {
        if (mediaPlayer != null) {
            seekBar.setMax(mediaPlayer.getDuration());
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (mediaPlayer != null) {
                        seekBar.setProgress(mediaPlayer.getCurrentPosition());
                        handler.postDelayed(this, 1000);
                    }
                }
            }, 1000);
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
}
