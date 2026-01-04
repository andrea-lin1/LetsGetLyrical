package edu.usc.csci310.project.controllers;
import edu.stanford.nlp.pipeline.*;
import edu.stanford.nlp.ling.*;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class LemmatizerController {

    private final StanfordCoreNLP pipeline;

    public LemmatizerController() {
        // Set up Stanford CoreNLP pipeline
        Properties props = new Properties();
        props.setProperty("annotators", "tokenize,ssplit,pos,lemma");
        this.pipeline = new StanfordCoreNLP(props);
    }

    @PostMapping("/lemmatize")
    public List<Map<String, String>> lemmatize(@RequestBody String text) {
        List<Map<String, String>> result = new ArrayList<>();

        CoreDocument doc = new CoreDocument(text);
        pipeline.annotate(doc);

        for (CoreLabel tok : doc.tokens()) {
            String word = tok.originalText();
            String lemma = tok.lemma();

            Map<String, String> map = new HashMap<>();
            map.put("word", word);
            map.put("lemma", lemma);

            result.add(map);
        }

        return result;
    }

}
