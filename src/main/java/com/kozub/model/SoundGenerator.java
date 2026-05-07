package com.kozub.model;

import javax.sound.sampled.*;
import java.io.*;

public class SoundGenerator {

	private static final float SAMPLE_RATE = 44100;

	public static void generateAll(String outputDir) {
		generateJumpSound(outputDir + "/land.wav");
		generateSpringSound(outputDir + "/spring.wav");
		generateBreakSound(outputDir + "/break.wav");
		generateDeathSound(outputDir + "/death.wav");
	}

	public static void generateMusic(String musicDir) {
		generateBgm(musicDir + "/bgm.wav");
	}

	private static void generateJumpSound(String path) {
		if (new File(path).exists()) return;
		int samples = (int)(SAMPLE_RATE * 0.15);
		byte[] data = new byte[samples];
		for (int i = 0; i < samples; i++) {
			double t = (double) i / SAMPLE_RATE;
			double freq = 400 + 600 * t / 0.15;
			double envelope = 1.0 - (double) i / samples;
			data[i] = (byte)(Math.sin(2 * Math.PI * freq * t) * 60 * envelope);
		}
		writeWav(path, data);
	}

	private static void generateSpringSound(String path) {
		if (new File(path).exists()) return;
		int samples = (int)(SAMPLE_RATE * 0.3);
		byte[] data = new byte[samples];
		for (int i = 0; i < samples; i++) {
			double t = (double) i / SAMPLE_RATE;
			double freq = 300 + 1200 * t / 0.3;
			double envelope = 1.0 - (double) i / samples;
			data[i] = (byte)(Math.sin(2 * Math.PI * freq * t) * 70 * envelope);
		}
		writeWav(path, data);
	}

	private static void generateBreakSound(String path) {
		if (new File(path).exists()) return;
		int samples = (int)(SAMPLE_RATE * 0.2);
		byte[] data = new byte[samples];
		java.util.Random rng = new java.util.Random(42);
		for (int i = 0; i < samples; i++) {
			double envelope = 1.0 - (double) i / samples;
			data[i] = (byte)((rng.nextDouble() * 2 - 1) * 50 * envelope);
		}
		writeWav(path, data);
	}

	private static void generateDeathSound(String path) {
		if (new File(path).exists()) return;
		int samples = (int)(SAMPLE_RATE * 0.6);
		byte[] data = new byte[samples];
		for (int i = 0; i < samples; i++) {
			double t = (double) i / SAMPLE_RATE;
			double freq = 500 - 400 * t / 0.6;
			double envelope = 1.0 - (double) i / samples;
			data[i] = (byte)(Math.sin(2 * Math.PI * freq * t) * 80 * envelope);
		}
		writeWav(path, data);
	}

	private static void generateBgm(String path) {
		if (new File(path).exists()) return;
		// ~12 секунд фоновой мелодии, зацикливается FXGL
		double duration = 12.0;
		int samples = (int)(SAMPLE_RATE * duration);
		byte[] data = new byte[samples];

		// Ноты мелодии (частоты) — простая весёлая последовательность
		double[] melody = {523, 587, 659, 784, 659, 587, 523, 440,
				523, 659, 784, 880, 784, 659, 523, 587};
		double noteLen = duration / melody.length;

		// Басовая линия
		double[] bass = {131, 165, 175, 196, 175, 165, 131, 110,
				131, 165, 196, 220, 196, 165, 131, 165};

		for (int i = 0; i < samples; i++) {
			double t = (double) i / SAMPLE_RATE;
			int noteIdx = (int)(t / noteLen) % melody.length;

			double melodyFreq = melody[noteIdx];
			double bassFreq = bass[noteIdx];

			// Позиция внутри ноты для envelope
			double notePos = (t % noteLen) / noteLen;
			double env = notePos < 0.05 ? notePos / 0.05 :
					notePos < 0.7 ? 1.0 :
					1.0 - (notePos - 0.7) / 0.3;

			// Мелодия (мягкий синус + гармоника)
			double mel = Math.sin(2 * Math.PI * melodyFreq * t) * 0.5
					+ Math.sin(2 * Math.PI * melodyFreq * 2 * t) * 0.15;

			// Бас
			double b = Math.sin(2 * Math.PI * bassFreq * t) * 0.3;

			double sample = (mel * env + b * 0.8) * 30;
			data[i] = (byte) Math.max(-127, Math.min(127, (int) sample));
		}
		writeWav(path, data);
	}

	private static void writeWav(String path, byte[] data) {
		try {
			AudioFormat format = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);
			ByteArrayInputStream bais = new ByteArrayInputStream(data);
			AudioInputStream ais = new AudioInputStream(bais, format, data.length);
			AudioSystem.write(ais, AudioFileFormat.Type.WAVE, new File(path));
		} catch (IOException e) {
			System.err.println("Failed to write sound: " + path);
		}
	}
}
