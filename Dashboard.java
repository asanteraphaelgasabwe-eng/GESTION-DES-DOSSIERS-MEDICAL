/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dashboard;

/**
 *
 * @author SHAURI
 */
import controllers.PatientController;
import controllers.MedecinController;
import controllers.ConsultationController;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Dashboard extends JPanel {

    private final PatientController patientController;
    private final MedecinController medecinController;
    private final ConsultationController consultationController;

    public Dashboard(PatientController pc, MedecinController mc, ConsultationController cc) {
        this.patientController = pc;
        this.medecinController = mc;
        this.consultationController = cc;
        setLayout(new GridLayout(2, 2, 15, 15));
        setBackground(new Color(240, 248, 255));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Création des graphiques
        add(createPatientChartPanel());       // Camembert patients par mutuelle (simulé)
        add(createConsultationBarChart());    // Barres : consultations par mois (simulé)
        add(createSpecialitePieChart());      // Camembert des spécialités
        add(createStatPanel());               // Panneau de statistiques simples
    }

    // Graphique 1 : Nombre de patients (camembert basé sur un champ fictif "mutuelle")
    private ChartPanel createPatientChartPanel() {
        DefaultPieDataset dataset = new DefaultPieDataset();
        int totalPatients = patientController.listerPatients().size();
        int avecMutuelle = 0;
        for (var p : patientController.listerPatients()) {
            if (p.getMutuelle() != null && !p.getMutuelle().trim().isEmpty()) {
                avecMutuelle++;
            }
        }
        int sansMutuelle = totalPatients - avecMutuelle;
        dataset.setValue("Avec mutuelle", avecMutuelle);
        dataset.setValue("Sans mutuelle", sansMutuelle);

        JFreeChart chart = ChartFactory.createPieChart(
            "Patients par mutuelle", dataset, true, true, false);
        chart.setBackgroundPaint(Color.WHITE);
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(new Color(240, 248, 255));
        plot.setLabelFont(new Font("Segoe UI", Font.PLAIN, 12));
        return new ChartPanel(chart);
    }

    // Graphique 2 : Consultations par mois (simulé, car tu n'as pas la date des consultations ?)
    // Ici on utilise des données simulées ou on peut compter par mois si la date est dispo.
    private ChartPanel createConsultationBarChart() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        // Pour l'exemple, on compte les consultations par mois (en se basant sur la date de consultation)
        // Si tes consultations ont une date, tu peux agréger. Sinon on simule.
        java.util.Map<String, Integer> moisCount = new java.util.HashMap<>();
        for (var c : consultationController.listerConsultations()) {
            String mois = c.getDateConsultation().format(DateTimeFormatter.ofPattern("MM/yyyy"));
            moisCount.put(mois, moisCount.getOrDefault(mois, 0) + 1);
        }
        if (moisCount.isEmpty()) {
            dataset.addValue(0, "Consultations", "Aucune");
        } else {
            for (var entry : moisCount.entrySet()) {
                dataset.addValue(entry.getValue(), "Consultations", entry.getKey());
            }
        }
        JFreeChart chart = ChartFactory.createBarChart(
            "Consultations par mois", "Mois", "Nombre", dataset);
        chart.setBackgroundPaint(Color.WHITE);
        return new ChartPanel(chart);
    }

    // Graphique 3 : Spécialités des médecins (camembert)
    private ChartPanel createSpecialitePieChart() {
        DefaultPieDataset dataset = new DefaultPieDataset();
        java.util.Map<String, Integer> speCount = new java.util.HashMap<>();
        for (var m : medecinController.listerMedecins()) {
            String spe = m.getSpecialite();
            if (spe == null || spe.trim().isEmpty()) spe = "Non spécifiée";
            speCount.put(spe, speCount.getOrDefault(spe, 0) + 1);
        }
        if (speCount.isEmpty()) {
            dataset.setValue("Aucun médecin", 1);
        } else {
            for (var entry : speCount.entrySet()) {
                dataset.setValue(entry.getKey(), entry.getValue());
            }
        }
        JFreeChart chart = ChartFactory.createPieChart(
            "Spécialités des médecins", dataset, true, true, false);
        chart.setBackgroundPaint(Color.WHITE);
        return new ChartPanel(chart);
    }

    // Panneau de statistiques
    private JPanel createStatPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Statistiques générales"));

        int nbPatients = patientController.listerPatients().size();
        int nbMedecins = medecinController.listerMedecins().size();
        int nbConsultations = consultationController.listerConsultations().size();

        panel.add(new JLabel("Total patients : " + nbPatients));
        panel.add(new JLabel("Total médecins : " + nbMedecins));
        panel.add(new JLabel("Total consultations : " + nbConsultations));

        return panel;
    }
}