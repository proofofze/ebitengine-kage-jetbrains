# Kage plugin build/publish targets.
# Secrets load from .env (gitignored). Signing cert/key live outside the repo.

# JDK 17+ required (Gradle); pick JDK 24 if present.
export JAVA_HOME := $(shell /usr/libexec/java_home -v 24 2>/dev/null || /usr/libexec/java_home)

# Load .env if present, exporting every var to child processes.
ifneq (,$(wildcard .env))
include .env
export
endif

GRADLE := ./gradlew

.PHONY: help build sign publish clean check-env

help: ## Show this help
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | \
		awk 'BEGIN{FS=":.*?## "}{printf "  \033[36m%-12s\033[0m %s\n",$$1,$$2}'

build: ## Build the signed-agnostic plugin zip
	$(GRADLE) buildPlugin

sign: check-env ## Sign the distribution
	$(GRADLE) signPlugin

publish: check-env ## Sign + upload to JetBrains Marketplace
	$(GRADLE) publishPlugin

clean: ## Remove build outputs
	$(GRADLE) clean

check-env: ## Verify required secrets are set
	@test -n "$(PRIVATE_KEY_PASSWORD)"   || { echo "PRIVATE_KEY_PASSWORD unset (check .env)"; exit 1; }
	@test -n "$(CERTIFICATE_CHAIN_FILE)" || { echo "CERTIFICATE_CHAIN_FILE unset (check .env)"; exit 1; }
	@test -n "$(PRIVATE_KEY_FILE)"       || { echo "PRIVATE_KEY_FILE unset (check .env)"; exit 1; }
	@test -n "$(JETBRAINS_PUBLISH_TOKEN)" || { echo "JETBRAINS_PUBLISH_TOKEN unset (export it or add to .env)"; exit 1; }
	@test -f "$(CERTIFICATE_CHAIN_FILE)" || { echo "cert file missing: $(CERTIFICATE_CHAIN_FILE)"; exit 1; }
	@test -f "$(PRIVATE_KEY_FILE)"       || { echo "key file missing: $(PRIVATE_KEY_FILE)"; exit 1; }
	@echo "env OK"
