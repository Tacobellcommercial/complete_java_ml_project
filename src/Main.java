import weka.core.Instances;
import weka.core.converters.ConverterUtils.DataSource;

import java.util.*;
import java.io.*;
import weka.core.*;
import weka.classifiers.Classifier;
import weka.classifiers.trees.J48;
import weka.core.converters.ConverterUtils.DataSource;
import java.io.*;
import java.util.*;


public class Main{
    public static void main(String[] args){
        Scanner scanner = new Scanner(System.in);

        List<String> questions = Arrays.asList(
                "What should the government do to help the poor?",
                "What is your stance on climate change?",
                "How should taxes be handled?",
                "What is the role of the military in the world?",
                "What is your view on social justice and equality?",
                "How should immigration be handled?",
                "What is your stance on taxation?",
                "What is the role of government in education?",
                "What should be the priority of the U.S foreign policy?",
                "How should the government address poverty?",
                "Political Affiliation?"
        );

        List<List<String>> options = Arrays.asList(
                Arrays.asList("More social welfare", "More school vouchers", "Implement job training", "Reduce government interference"),
                Arrays.asList("Government should regulate emissions", "Free market should drive environmental change", "Not a problem", "Should adapt not prevent"),
                Arrays.asList("Higher taxes on the wealthy", "Flat taxes for everybody", "Lower corporate taxes", "No taxes at all"),
                Arrays.asList("The U.S should be strong and ready to defend itself and its allies, but only get involved when necessary", "Maintain powerful military, only use it as a tool of diplomacy", "Reduce military spending, focus on diplomacy, reduce intervention", "Cut military spending and use savings to fund social programs"),
                Arrays.asList("Equality of opportunity is key, gvoernment should ensure equal access", "Government should protect and promote equal rights for all, combat systemic racism", "Social justice should focus on improving the lives of working class people", "Social justice requires systemic change, aiming for equity in wealth, health and opportunity"),
                Arrays.asList("Secure borders and reduce illegal immigration, but allow legal immigrants to come through strict process", "Create pathway to citizenship for immigrants and protections for refugees", "Immigration should be controlled but provide pathways for those seeking economic opportunities", "Open borders and provide full rights and integration opportunities for all immigrants"),
                Arrays.asList("Lower taxes across the board, especially for businesses, to encourage investment and growth", "Raise taxes on the wealthy and corporations to reduce inequality and fund social services", "Implement progressive taxes, where those who can afford to pay more should contribute more", "Tax pollution and resource extraction heavily and redistribute wealth to combat environmental harm"),
                Arrays.asList("Schools should be run by the private sector and parents should have the freedom to choose education providers", "Ensure that all children have access to high quality education", "Focus on education reform that gives resources to teachers and schools while also making sure there’s equal opportunity for everybody", "Provide free, quality public education, including college to all students and focus on environmental sustainability curriculum"),
                Arrays.asList("Protect American interests, promote democracy, remain strong in the world", "Promote human rights and democracy, maintain global leadership in diplomacy", "Focus on peaceful diplomacy, reduce military intervention, focus on cooperation with international organizations", "Focus on global climate agreements, environmental sustainability, and leading the world in green innovation"),
                Arrays.asList("Promote job creation through a pro-business environment and reduce welfare programs", "Increase funding for social programs like food stamps, housing subsidies and healthcare", "Improve access to education and job training, ensuring citizens can move through the economy with more ease", "Provide universal basic income and support environmental justice programs to fight poverty"),
                Arrays.asList("Republican", "Democrat", "Liberal", "Green Party")
        );

        List<String> answers = new ArrayList<>();

        for (int i=0; i<questions.size(); i++){
            String answer = "";
            System.out.println((i+1) + ". " + questions.get(i));
            System.out.println();

            for (int j = 0; j<options.get(i).size(); j++){
                System.out.println((j+1)+". " + options.get(i).get(j));
            }

            System.out.println();
            System.out.println("Enter your (A, B, C or D): ");
            answer = scanner.nextLine().toUpperCase();

            while (!(answer.equals("A") || answer.equals("B") || answer.equals("C") || answer.equals("D"))){
                System.out.println("Please enter A, B, C, or D!");
                answer = scanner.nextLine().toUpperCase();
            }

            answers.add(answer);
        }
        try {
            FileWriter writer = new FileWriter("../SurveyResults.csv", true);
            BufferedWriter bufferedWriter = new BufferedWriter(writer);
            // bufferedWriter.write("User_ID,");
            // for (int i=1; i<=questions.size(); i++){
            //     bufferedWriter.write("Q" + i);
            //     if (i<questions.size()) {
            //         bufferedWriter.write(",");
            //     }
            // }

            bufferedWriter.write("\n");

            BufferedReader reader = new BufferedReader(new FileReader("SurveyResults.csv"));
            String line;
            int lastUserId = 0;
            while ((line = reader.readLine()) != null) {
                String[] columns = line.split(",");
                try{
                    int userId = Integer.parseInt(columns[0].trim());
                    lastUserId = userId;
                }catch (Exception e){
                    //just skip.
                }
                reader.close();
            }

            bufferedWriter.write(lastUserId + 1 + ",");

            for (int i = 0; i < answers.size(); i++) {
                bufferedWriter.write(answers.get(i));
                // Add a comma only if this is not the last answer
                if (i < answers.size() - 1) {
                    bufferedWriter.write(",");
                }
            }

            bufferedWriter.newLine();
            bufferedWriter.close();
            System.out.println("Saved");
        } catch (IOException e) {
            e.printStackTrace();
        }

        answers.remove(0);
        String actualLabel = answers.remove(answers.size()-1);
        try{
            Classifier classifier = (Classifier) weka.core.SerializationHelper.read("j48model.model");
            ArrayList<Attribute> attributes = new ArrayList<>();
            for (int i=0; i<questions.size() - 1; i++){
                attributes.add(new Attribute("Q"+(i+1), Arrays.asList("A", "B", "C", "D")));
            }

            Instances data = new Instances("SurveyData", attributes, 1);
            data.setClassIndex(data.numAttributes() - 1);

            double[] values = new double[data.numAttributes()];
            for (int i=0; i<answers.size(); i++){
                if (answers.get(i) == "A"){
                    values[i] = 0;
                }else if (answers.get(i)=="B"){
                    values[i] = 1;
                }else if (answers.get(i)=="C"){
                    values[i] = 2;
                }else if (answers.get(i) == "D"){
                    values[i] = 3;
                }
            }

            Instance instance = new DenseInstance(1.0, values);
            instance.setDataset(data);

            double predictedLabel =  classifier.classifyInstance(instance);
            String predictedPolitics = data.classAttribute().value((int) predictedLabel);
            if (predictedPolitics == "A"){
                predictedPolitics = "Republican";
            }else if (predictedPolitics == "B"){
                predictedPolitics = "Democrat";
            }else if (predictedPolitics == "C"){
                predictedPolitics = "Liberal";
            }else if (predictedPolitics == "D"){
                predictedPolitics = "Green Party";
            }
            System.out.println(predictedPolitics + "; did we get it right?");
        }catch (Exception e){
            e.printStackTrace();
        }
    }
}