package anova;

import java.util.*;
import java.util.List;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import javax.swing.*;
import org.apache.commons.math3.distribution.FDistribution;
import org.apache.commons.math3.distribution.TDistribution;

public class Anova extends JFrame{
	private static final long serialVersionUID = 1L;
	private static final String propFile = "src/anova/coef.properties";
	private static double koef, postotak;
	private JTextArea inputArea, outputArea;
	private JButton anovaButton, contrastButton;
	private PropertyReader pr;
	private List<List<Double>> groups = new ArrayList<>();
	private int k, n, df1, df2, df3;
	private double grandSum, grandMean, SSA, SSE, SST, MSA, MSE;
	private double groupMeans[], effects[];
	
	public Anova() {
		setTitle("ANOVA i kontrasti");
		setSize(600,400);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		pr = new PropertyReader(propFile);
		postotak = pr.getProperty("povjerenje")/100;
		koef = 1-((1 - postotak)/2);
		initGUI();
		setLocationRelativeTo(null);
	}
	
	private void initGUI() {
		// panel za unos
		JPanel inputPanel = new JPanel(new BorderLayout());
		JLabel inputLabel = new JLabel("Unesite podatke [mjerenja odvojite tačkom-zarezom, a alternative novim redom]");
		inputLabel.setOpaque(true);
		inputLabel.setBackground(new Color(173, 204, 202));
		inputArea = new JTextArea(8,50);
		inputArea.setBorder(BorderFactory.createLineBorder(new Color(158, 64, 13)));
		JScrollPane inputScrollPane = new JScrollPane(inputArea);
		inputPanel.add(inputLabel, BorderLayout.NORTH);
		inputPanel.add(inputScrollPane, BorderLayout.CENTER);
		
		// panel za ispis rezultata
		JPanel outputPanel = new JPanel(new BorderLayout());
		JLabel outputLabel = new JLabel("Rezultati:");
		outputLabel.setOpaque(true);
		outputLabel.setBackground(new Color(173, 204, 202));
		outputArea = new JTextArea(8,50);
		outputArea.setEditable(false);
		outputArea.setBorder(BorderFactory.createLineBorder(new Color(158, 64, 13)));
		JScrollPane outputScrollPane = new JScrollPane(outputArea);
		outputPanel.add(outputLabel, BorderLayout.NORTH);
		outputPanel.add(outputScrollPane, BorderLayout.CENTER);
		
		// panel za dugme
		JPanel buttonPanel = new JPanel();
		buttonPanel.setBackground(new Color(173, 204, 202));
		// anova dugme
		anovaButton = new JButton("ANOVA");
		anovaButton.setPreferredSize(new Dimension(150,40));
		anovaButton.setBackground(new Color(115, 144, 153));
		anovaButton.setForeground(new Color(56, 44, 38));
		anovaButton.setFocusPainted(false);
		// kontrast dugme
		contrastButton = new JButton("KONTRASTI");
		contrastButton.setPreferredSize(new Dimension(150,40));
		contrastButton.setBackground(new Color(115, 144, 153));
		contrastButton.setForeground(new Color(56, 44, 38));
		contrastButton.setFocusPainted(false);
		
		buttonPanel.add(anovaButton);
		buttonPanel.add(Box.createRigidArea(new Dimension(20,0)));
		buttonPanel.add(contrastButton);
		
		// glavni panel
		JPanel mainPanel = new JPanel();
		mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
		mainPanel.setBackground(new Color(173, 204, 202));
		mainPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
		mainPanel.add(inputPanel);
		mainPanel.add(Box.createRigidArea(new Dimension(0,10)));
		mainPanel.add(buttonPanel);
		mainPanel.add(Box.createRigidArea(new Dimension(0,10)));
		mainPanel.add(outputPanel);
		
		add(mainPanel);
		
		anovaButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				performAnova();
			}
		});
		
		contrastButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				performContrast();
			}
		});
		
		contrastButton.setEnabled(false);
	}
	
	private void parseInput() throws Exception{
		String input = inputArea.getText().trim();
		String lines[] = input.split("\\n");
		groups = new ArrayList<>();
		
		NumberFormat format = NumberFormat.getInstance(Locale.ENGLISH);
		
		for(String line: lines) {
			if(line.strip().isEmpty())
				continue;
			
			String tokens[] = line.split(";");
			List<Double> group = new ArrayList<>();
			
			for(String token: tokens) {
				Number number = format.parse(token.strip());
				group.add(number.doubleValue());
			}
			
			groups.add(group);
		}
		
		k = groups.size();
		n = groups.get(0).size();
	}
	
	private boolean sameNumberOfMeasurements() {
		for(List<Double> group: groups) {
			if(group.size() != n) {
				outputArea.setText("Sve alternative moraju imati isti broj mjerenja!");
				return false;
			}
		}
		return true;
	}

	private void calculate() {
		df1 = k-1;
		df2 = k*(n-1);
		df3 = k*n-1;
		
		grandSum = 0.0;
		groupMeans = new double[k];
		for(int i=0; i<k; i++) {
			double sum = 0.0;
			for(Double val: groups.get(i)) {
				sum += val;
			}
			groupMeans[i] = sum / n;
			grandSum += sum;
		}
		
		grandMean = grandSum / (k*n);
		
		effects = new double[k];
		for(int i=0; i<k; i++) {
			effects[i] = groupMeans[i] - grandMean;
		}
		
		// groupMeans = srednje vrijednosti alternativa
		SSA = 0.0;
		for(double mean: groupMeans) {
			SSA += n * Math.pow(mean - grandMean, 2);
		}
		
		SSE = 0.0;
		for(int i=0; i<k; i++) {
			for(double val: groups.get(i)) {
				SSE += Math.pow(val - groupMeans[i], 2);
			}
		}
		
		MSA = SSA/df1;
		MSE = SSE/df2;
		
		SST = SSA + SSE;
	}
	
	void performAnova() {
		try {
			anovaButton.setEnabled(false);
			contrastButton.setEnabled(false);
			parseInput();
			if(!sameNumberOfMeasurements())
				return;
			calculate();
			
			StringBuilder sb = new StringBuilder();
			sb.append(" Srednje vrijednosti:  |");
			for(int i=0; i<k; i++) {
				sb.append(String.format(" alt%d: %.4f |", (i+1), groupMeans[i]));
			}
			
			sb.append("\n Efekti:                      |");
			for(int i=0; i<k; i++) {
				sb.append(String.format(" alt%d: %.4f |", (i+1), effects[i]));
			}
			
			sb.append(String.format("\nUkupna srednja vrijednost: %.4f\n", grandMean));
			
			// F-vrijednost (izracunata)
			double F = MSA/MSE;
			
			// F-vrijednost (tabelarna)
			FDistribution fDist = new FDistribution(df1, df2);
			double fCrit = fDist.inverseCumulativeProbability(koef);
			double varDueToDiffInAlternatives = SSA / SST;
			double varDueToError = SSE / SST;
			
			StringBuilder summary = new StringBuilder();
			summary.append("=== ANOVA REZULTATI ===\n");
			summary.append(String.format("k= %d  [alternative]  |  n= %d  [mjerenja]\n", k, n));
			summary.append(sb.toString() + "\n");
			summary.append(String.format("ALTERNATIVE: SSA= %.4f  |  k-1= %d  |  MSA= %.4f\n", SSA, df1, MSA));
			summary.append(String.format("GREŠKA: SSE= %.4f  |  k(n-1)= %d  |  MSE= %.4f\n", SSE, df2, MSE));
			summary.append(String.format("TOTAL: SST= %.4f  |  kn-1= %d\n", SST, df3));
			summary.append(String.format("Izračunata F-vrijednost: %.4f\n", F));
			summary.append(String.format("F-vrijednost [1-alfa = %.3f]: %.4f\n", koef, fCrit));
			summary.append(String.format("\nVarijacija usljed razlika između alternativa: %.3f (%.1f%%)\n", varDueToDiffInAlternatives, varDueToDiffInAlternatives*100));
			summary.append(String.format("Varijacija usljed greške mjerenja: %.3f (%.1f%%)\n", varDueToError, varDueToError*100));
			
			if(F > fCrit) {
				summary.append("Zaključak: postoji statistički značajna razlika između alternativa.\n");
			} else {
				summary.append("Zaključak: nema statistički značajne razlike između alternativa.\n");
			}
			
			outputArea.setText(summary.toString());
			
			contrastButton.setEnabled(true);
		} catch(Exception e) {
			outputArea.setText("Greška: " + e.getMessage());
			e.printStackTrace();
		}
	}
	
	// ispis onih kod kojih postoji značajna razlika
	
	private void performContrast() {
		try {
			StringBuilder summary = new StringBuilder();
			summary.append("=== KONTRASTI ANALIZA ===\n");

			TDistribution tDist = new TDistribution(df2);
			double tValue = tDist.inverseCumulativeProbability(koef);
			
			summary.append("Postoji statistički značajna razlika izmedju sistema: ");
			
			for(int i=0; i<k-1; i++) {
				for(int j=i+1; j<k; j++) {
					double c = effects[i] - effects[j];
					double Sc = Math.sqrt((2*MSE)/(k*n));
					double margin = tValue * Sc;
					double lower = c - margin;
					double upper = c + margin;
					
					//summary.append(String.format("Kontrast: alt%d - alt%d:\n", i+1, j+1));
					//summary.append(String.format("  c[%d-%d]= %.4f\n", i+1, j+1, c));
					//summary.append(String.format("  Sc = %.4f\n", Sc));
					//summary.append(String.format("  %.2f%% interval povjerenja: (%.4f, %.4f)\n", postotak*100, lower, upper));
					
					if(upper < 0 || lower > 0) {
						//summary.append("Zaključak: postoji statistički značajna razlika.\n");
						summary.append(String.format("(%d i %d); ", i+1, j+1));
					} //else {
						//summary.append("Zaključak: nema statistički značajne razlike.\n");
					//}
					
					//summary.append("\n");
				}
			}
			
			outputArea.append("\n" + summary.toString());
		} catch(Exception e) {
			outputArea.setText("Greška: " + e.getMessage());
			e.printStackTrace();
		} finally {
			contrastButton.setEnabled(false);
			anovaButton.setEnabled(true);
		}
		
	}
	
	public static void main(String args[]) {
		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				new Anova().setVisible(true);;
			}
		});
	}
}
