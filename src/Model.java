import weka.core.*;
import weka.core.converters.CSVLoader;
import weka.classifiers.Classifier;
import weka.classifiers.trees.J48;
import weka.classifiers.Evaluation;
import weka.core.converters.ArffSaver;
import java.io.*;
import java.util.*;

public class Model{

    public static Instances loadData(String filePath) throws Exception{
        CSVLoader loader = new CSVLoader();
        loader.setSource(new File(filePath));
        Instances data = loader.getDataSet();
        data.deleteAttributeAt(0);
        data.setClassIndex(data.numAttributes() - 1);
        return data;
    }

    public static void convertLetterToNumber(Instances data){
        for (int i=0; i<data.numAttributes()-1; i++){
            Attribute attribute = data.attribute(i);
            if (attribute.isNominal()){
                for (int j=0; j<data.numInstances(); j++){
                    String value = data.instance(j).stringValue(i);
                    if (value == "A"){
                        data.instance(j).setValue(i, 0);
                    }else if (value == "B"){
                        data.instance(j).setValue(i, 1);
                    }else if (value == "C"){
                        data.instance(j).setValue(i, 2);
                    }else if (value == "D"){
                        data.instance(j).setValue(i, 3);
                    }
                }
            }
        }
    }

    public static void saveModel(Classifier classifier, String modelPath) throws Exception{
        ObjectOutputStream outStream = new ObjectOutputStream(new FileOutputStream(modelPath));
        outStream.writeObject(classifier);
        outStream.close();
    }

    public static void trainModel(String filePath, String modelPath) throws Exception{
        Instances data = loadData(filePath);

        convertLetterToNumber(data);

        int trainSize = (int) Math.round(data.numInstances() * 0.7);
        int testSize = data.numInstances() - trainSize;
        Instances trainData = new Instances(data, 0,  trainSize);
        Instances testData = new Instances(data, trainSize,testSize);
        Classifier classifier = new J48();
        classifier.buildClassifier(trainData);

        Evaluation evaluation = new Evaluation(trainData);
        evaluation.evaluateModel(classifier, testData);

        System.out.println(evaluation.toSummaryString());

        saveModel(classifier, modelPath);
        System.out.println("It works!");
    }
    public static void main(String[] args){
        try {
            String csvFilePath = "SurveyResults.csv";
            String modelPath = "j48model.model";

            trainModel(csvFilePath, modelPath);
        }catch(Exception e){
            e.printStackTrace();
        }
    }

}