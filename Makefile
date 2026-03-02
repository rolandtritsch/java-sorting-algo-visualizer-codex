ARGS ?= 100 100 10
ALGORITHM ?= quick-sort
MVN := mvn -Dmaven.repo.local=./.m2

.DEFAULT_GOAL := help

.PHONY: clean
clean: ## Remove all build artifacts
	$(MVN) clean

.PHONY: compile
compile: ## Compile the source code
	$(MVN) compile

.PHONY: coverage
coverage: ## Run tests and generate a JaCoCo coverage report
	$(MVN) test jacoco:report@report-quicksort

.PHONY: help
help: ## Show help for all targets
	@echo "Available targets:"
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | sort | awk 'BEGIN {FS = ":.*?## "}; {printf "\033[36m%-20s\033[0m %s\n", $$1, $$2}'

.PHONY: lint
lint: ## Check code formatting with Spotless (google-java-format)
	$(MVN) spotless:check

.PHONY: lint-fix
lint-fix: ## Auto-fix code formatting with Spotless (google-java-format)
	$(MVN) spotless:apply

.PHONY: mutation
mutation: ## Run mutation tests with PiTest
	$(MVN) pitest:mutationCoverage

.PHONY: package
package: ## Package the application into a distributable artifact
	$(MVN) package

.PHONY: run
run: compile ## Run the application with ARGS
	$(MVN) exec:java -Dexec.mainClass="Visualizer" -Dexec.args="$(ARGS) --algorithm $(ALGORITHM)"

.PHONY: run-gui
run-gui: compile ## Run the application in GUI mode with ARGS
	$(MVN) exec:java -Dexec.mainClass="Visualizer" -Dexec.args="$(ARGS) --algorithm $(ALGORITHM) --gui"

.PHONY: run-hello
run-hello: compile ## Run the hello application
	$(MVN) exec:java -Dexec.mainClass="HelloWorld"

.PHONY: test
test: ## Run the test suite
	$(MVN) test

.PHONY: verify
verify: verify-coverage verify-mutation ## Run all checks and verify the build

.PHONY: verify-coverage
verify-coverage: ## Verify JaCoCo line coverage threshold (80%)
	$(MVN) verify

.PHONY: verify-mutation
verify-mutation: ## Verify PiTest mutation score and test strength thresholds (80%)
	$(MVN) pitest:mutationCoverage

.PHONY: zip
zip: ## Zip up the repo
	zip -r lab-004-repo.zip . \
		--exclude "*/Visualizer.java" \
		--exclude "*/QuickSort.java" \
		--exclude "*/BubbleSort.java" \
		--exclude "*/SortView.java" \
		--exclude "*/VisualizerTest.java" \
		--exclude "*/BubbleSortTest.java" \
		--exclude "target/*" \
		--exclude ".devcontainer/*" \
		--exclude ".git/*" \
		--exclude ".m2/*" \
		--exclude ".vscode/*"
