package com.nayepankh;

import java.io.*;
import java.util.*;

public class DataStore {
	private static final String FILE_PATH = "data/donors.ser";

	public static void save(List<Donor> donors) {
		File dir = new File("data");
		if (!dir.exists())
			dir.mkdirs();

		try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_PATH))) {
			oos.writeObject(donors);
			System.out.println("✅ Data saved successfully!");
		} catch (IOException e) {
			System.err.println("❌ Save error: " + e.getMessage());
		}
	}

	@SuppressWarnings("unchecked")
	public static List<Donor> load() {
		File file = new File(FILE_PATH);
		if (!file.exists())
			return new ArrayList<>();

		try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
			return (List<Donor>) ois.readObject();
		} catch (IOException | ClassNotFoundException e) {
			System.err.println("❌ Load error: " + e.getMessage());
			return new ArrayList<>();
		}
	}
}