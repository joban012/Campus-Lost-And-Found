package service;

import java.util.ArrayList;
import java.util.List;

import claim.ClaimRequest;
import claim.ClaimStatus;
import itemmodule.ItemStatus;
import utility.FileStorageManager;

public class ClaimService {

    private List<ClaimRequest> claims = new ArrayList<>();
    private FileStorageManager storage = new FileStorageManager();

    public void submitClaim(ClaimRequest claim) {
        if (claim == null) {
            throw new IllegalArgumentException("Claim cannot be null.");
        }
        if (claim.getClaimId() == null || claim.getClaimId().trim().isEmpty()) {
            throw new IllegalArgumentException("Claim ID cannot be empty.");
        }

        for (ClaimRequest existingClaim : claims) {
            if (existingClaim.getClaimId().equals(claim.getClaimId())) {
                throw new IllegalArgumentException("Claim ID already exists.");
            }
        }
        claims.add(claim);
        String data = claim.getClaimId() + "|" +
                claim.getClaimant().getUserId() + "|" +
                claim.getItem().getItemId() + "|" +
                claim.getItem().getItemName() + "|" +
                claim.getDescription() + "|" +
                claim.getStatus();
        storage.writeFile("data/claims.txt", data);
        System.out.println("Claim submitted successfully!");
    }

    public void approveClaim(String claimId) {
        ClaimRequest claim = searchClaimById(claimId);
        if (claim == null) {
            throw new IllegalArgumentException("Claim not found.");
        }

        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new IllegalStateException("Claim has already been processed.");
        }
        if (claim.getItem().getStatus() == ItemStatus.CLAIMED) {
            throw new IllegalStateException("This item has already been claimed.");
        }
        claim.setStatus(ClaimStatus.APPROVED);
        claim.getItem().setStatus(ItemStatus.CLAIMED);
        updateClaimInFile(claim);
        System.out.println("Claim approved successfully!");
    }

    public void rejectClaim(String claimId) {
        ClaimRequest claim = searchClaimById(claimId);
        if (claim == null) {
            throw new IllegalArgumentException("Claim not found.");
        }

        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new IllegalStateException("Claim has already been processed.");
        }
        claim.setStatus(ClaimStatus.REJECTED);
        updateClaimInFile(claim);
        System.out.println("Claim rejected successfully!");
    }

    private void updateClaimInFile(ClaimRequest claim) {
        List<String> lines = storage.readAllLines("data/claims.txt");
        List<String> updatedLines = new ArrayList<>();
        for (String line : lines) {
            String[] parts = line.split("\\|", -1);
            if (parts.length == 6 &&
                    parts[0].equalsIgnoreCase(claim.getClaimId())) {
                parts[5] = claim.getStatus().toString();
                line = String.join("|", parts);
            }
            updatedLines.add(line);
        }
        storage.overwriteFile("data/claims.txt", updatedLines);
    }

    public List<ClaimRequest> viewAllClaims() {
        if (claims.isEmpty()) {
            System.out.println("No claims available.");
        }
        return new ArrayList<>(claims);
    }

    public ClaimRequest searchClaimById(String claimId) {
        if (claimId == null || claimId.trim().isEmpty()) {
            throw new IllegalArgumentException("Claim ID cannot be empty.");
        }

        for (ClaimRequest claim : claims) {
            if (claim.getClaimId().equalsIgnoreCase(claimId)) {
                return claim;
            }
        }
        return null;
    }
}