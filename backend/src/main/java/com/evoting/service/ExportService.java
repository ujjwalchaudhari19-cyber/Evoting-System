package com.evoting.service;

import com.evoting.dto.ElectionResultsResponse;
import com.evoting.entity.Election;
import com.evoting.exception.ApiException;
import com.evoting.exception.InvalidElectionStateException;
import com.evoting.repository.BallotBoxRepository;
import com.evoting.repository.CandidateRepository;
import com.evoting.repository.ElectionRepository;
import com.evoting.repository.VoterStatusRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.awt.Color;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExportService {

    private final ElectionRepository electionRepository;
    private final CandidateRepository candidateRepository;
    private final BallotBoxRepository ballotBoxRepository;
    private final VoterStatusRepository voterStatusRepository;
    private final VoteService voteService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Transactional(readOnly = true)
    public byte[] exportResultsPdf(UUID electionId) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> ApiException.notFound("ELECTION_NOT_FOUND", "Election not found"));

        if (election.getState() != Election.State.CLOSED) {
            throw new InvalidElectionStateException("Can only export results for CLOSED elections");
        }

        ElectionResultsResponse results = voteService.getResults(electionId);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, baos);
            document.open();

            // Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph("Election Results Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(10);
            document.add(title);

            // Election info
            Font infoFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
            document.add(new Paragraph("Election: " + election.getTitle(), infoFont));
            document.add(new Paragraph("State: " + election.getState(), infoFont));
            document.add(new Paragraph("Generated: " + java.time.OffsetDateTime.now().format(DATE_FORMATTER), infoFont));
            document.add(new Paragraph("Total Votes: " + results.getTotalVotes(), infoFont));
            document.add(new Paragraph("Eligible Voters: " + results.getEligibleVoters(), infoFont));
            document.add(new Paragraph("Turnout: " + String.format("%.2f%%", results.getTurnoutPercentage()), infoFont));
            document.add(new Paragraph(" ", infoFont)); // spacer

            // Results table
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1, 4, 2, 2});

            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            addTableHeader(table, headerFont, "#", "Candidate", "Votes", "Percentage");

            int rank = 1;
            for (ElectionResultsResponse.CandidateResult candidate : results.getCandidates()) {
                addTableRow(table, cellFont,
                        String.valueOf(rank++),
                        candidate.getCandidateName(),
                        String.valueOf(candidate.getVotes()),
                        String.format("%.2f%%", candidate.getPercentage())
                );
            }

            document.add(table);
            document.close();

            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF", e);
        }
    }

    @Transactional(readOnly = true)
    public byte[] exportResultsCsv(UUID electionId) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> ApiException.notFound("ELECTION_NOT_FOUND", "Election not found"));

        if (election.getState() != Election.State.CLOSED) {
            throw new InvalidElectionStateException("Can only export results for CLOSED elections");
        }

        ElectionResultsResponse results = voteService.getResults(electionId);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             OutputStreamWriter writer = new OutputStreamWriter(baos, StandardCharsets.UTF_8)) {

            // Header
            writer.write("Election Results Export\n");
            writer.write("Election," + escapeCsv(election.getTitle()) + "\n");
            writer.write("State," + election.getState() + "\n");
            writer.write("Generated," + java.time.OffsetDateTime.now().format(DATE_FORMATTER) + "\n");
            writer.write("Total Votes," + results.getTotalVotes() + "\n");
            writer.write("Eligible Voters," + results.getEligibleVoters() + "\n");
            writer.write("Turnout Percentage," + String.format("%.2f", results.getTurnoutPercentage()) + "\n");
            writer.write("\n");

            // Column headers
            writer.write("Rank,Candidate,Votes,Percentage\n");

            // Data rows
            int rank = 1;
            for (ElectionResultsResponse.CandidateResult candidate : results.getCandidates()) {
                writer.write(String.format("%d,%s,%d,%.2f\n",
                        rank++,
                        escapeCsv(candidate.getCandidateName()),
                        candidate.getVotes(),
                        candidate.getPercentage()
                ));
            }

            writer.flush();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate CSV", e);
        }
    }

    private void addTableHeader(PdfPTable table, Font font, String... headers) {
        for (String header : headers) {
            com.lowagie.text.pdf.PdfPCell cell = new com.lowagie.text.pdf.PdfPCell(new Phrase(header, font));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setBackgroundColor(new Color(200, 200, 200));
            cell.setPadding(5);
            table.addCell(cell);
        }
    }

    private void addTableRow(PdfPTable table, Font font, String... cells) {
        for (String cellText : cells) {
            com.lowagie.text.pdf.PdfPCell cell = new com.lowagie.text.pdf.PdfPCell(new Phrase(cellText, font));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(5);
            table.addCell(cell);
        }
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}