# Model card — quality unvalidated

Deployment default: no model artifact. Category, confidence and independent test metrics are unavailable. The service truthfully returns UNVALIDATED and modelVersion=none-unvalidated. The target macro F1 ≥0.75 has not been established.

TrainingPipeline implements actual Weka 3.8.6 baseline ZeroR, NaiveBayesMultinomial, Logistic and calibrated SMO with a linear (degree 1 PolyKernel) kernel. Unicode NFKC, case normalization, basic Arabic diacritic/alef handling and French/English/Arabic stop words precede StringToWordVector TF/IDF (5,000-word limit). These are basic multilingual preprocessing rules, not validated Arabic linguistic analysis.

Validation macro F1 chooses the model; final test evaluation and baseline evaluation are written once after selection. Reports include accuracy, macro precision/recall/F1, per-class metrics/support, confusion matrix, seed=42, dataset SHA-256 and partition IDs. Vocabulary and IDF fit only on training data. The selected model is not refit on validation or test data. Human-review flags are workflow metadata requiring a real review process; the software cannot independently prove a review occurred.

Reproduce after legitimate annotations exist:

~~~powershell
.\mvnw.cmd install
.\mvnw.cmd -pl ml-service org.codehaus.mojo:exec-maven-plugin:3.6.2:java '-Dexec.mainClass=ma.forsati.ml.TrainingPipeline' '-Dexec.args=datasets/private/annotations.jsonl models/candidate-v1'
~~~

Use an absolute annotation path when running from a different working directory. Review evaluation.json and model/dataset lineage before setting MODEL_PATH to the operator-controlled model.bin. Never deserialize user-provided files: Weka serialization is Java serialization. Synthetic JUnit artifacts only verify training/loading mechanics and are not deployment-quality models. No metrics from them are presented as Moroccan job-classification quality.

Recommended taxonomy for annotation: Software Engineering; Data and AI; Cloud and DevOps; Cybersecurity; IT Support and Networks; Industrial Engineering; Finance and Accounting; Marketing and Sales; Human Resources; Supply Chain and Logistics; Customer Service; Other. The actual training class list derives from reviewed labels and is serialized with the model.

Skill extraction is dictionary/regex NLP, explicitly distinct from the supervised classifier. Its empirical precision/recall on an independently annotated real sample is also unmeasured.
