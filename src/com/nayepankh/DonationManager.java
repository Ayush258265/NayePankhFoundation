package com.nayepankh;

import java.util.*;
import java.util.stream.Collectors;

public class DonationManager {
	private List<Donor> donors = new ArrayList<>();

	public void addDonor(Donor d) {
		donors.add(d);
	}

	public List<Donor> getAllDonors() {
		return new ArrayList<>(donors);
	}

	public List<Donor> searchByName(String keyword) {
		return donors.stream().filter(d -> d.getName().toLowerCase().contains(keyword.toLowerCase()))
				.collect(Collectors.toList());
	}

	public List<Donor> searchByProject(String project) {
		return donors.stream().filter(d -> d.getProject().toLowerCase().contains(project.toLowerCase()))
				.collect(Collectors.toList());
	}

	public double getTotalDonations() {
		return donors.stream().mapToDouble(Donor::getAmount).sum();
	}

	public String generateReport() {
		StringBuilder sb = new StringBuilder();
		sb.append("========== NayePankh Foundation Report ==========\n");
		sb.append("Total Donors: ").append(donors.size()).append("\n");
		sb.append("Total Donations: ₹").append(String.format("%.2f", getTotalDonations())).append("\n");
		sb.append("=================================================\n\n");
		sb.append("Donor List:\n");
		for (Donor d : donors) {
			sb.append("  ").append(d).append("\n");
		}
		return sb.toString();
	}

	public void setDonors(List<Donor> donors) {
		this.donors = new ArrayList<>(donors);
	}
}