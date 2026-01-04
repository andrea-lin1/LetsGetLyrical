package edu.usc.csci310.project.services;
import edu.stanford.nlp.pipeline.*;
import edu.stanford.nlp.ling.CoreLabel;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class LemmatizerService {
    private final StanfordCoreNLP pipeline;

    public LemmatizerService() {
        Properties props = new Properties();
        props.setProperty("annotators", "tokenize,ssplit,pos,lemma");
        this.pipeline = new StanfordCoreNLP(props);
    }

    public List<String> lemmatize(String text) {
        CoreDocument doc = new CoreDocument(text);
        pipeline.annotate(doc);

        List<String> lemmas = new ArrayList<>();
        for (CoreLabel token : doc.tokens()) {
            String lemma = token.lemma().toLowerCase();
            if (lemma.length() > 2) lemmas.add(lemma);
        }
        return lemmas;
    }
}
