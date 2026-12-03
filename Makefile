APP_NAME := harness-demo-java-app
IMAGE_TAG ?= local
CHART := deploy/helm/harness-demo-java-app
MVN ?= ./mvnw

.PHONY: test package verify security docker-build compose-up compose-down \
	k8s-render k8s-apply helm-lint helm-template render-sto-pipeline

test:
	$(MVN) --batch-mode --no-transfer-progress test

package:
	$(MVN) --batch-mode --no-transfer-progress package

verify:
	$(MVN) --batch-mode --no-transfer-progress clean verify

security:
	$(MVN) --batch-mode --no-transfer-progress verify -Psecurity

docker-build:
	docker build --build-arg APP_VERSION=$(IMAGE_TAG) -t $(APP_NAME):$(IMAGE_TAG) .

compose-up:
	docker compose up --build --wait

compose-down:
	docker compose down

k8s-render:
	kubectl kustomize deploy/kubernetes/base

k8s-apply:
	kubectl apply -k deploy/kubernetes/base

helm-lint:
	helm lint $(CHART)

helm-template:
	helm template $(APP_NAME) $(CHART)

# Renders .harness/sto-scs-pipeline.yaml.template. Requires HARNESS_ORG_ID, HARNESS_PROJECT_ID and
# HARNESS_GIT_CONNECTOR in the environment.
render-sto-pipeline:
	$(if $(HARNESS_ORG_ID),,$(error Set HARNESS_ORG_ID))
	$(if $(HARNESS_PROJECT_ID),,$(error Set HARNESS_PROJECT_ID))
	$(if $(HARNESS_GIT_CONNECTOR),,$(error Set HARNESS_GIT_CONNECTOR))
	@mkdir -p target
	envsubst '$${HARNESS_ORG_ID} $${HARNESS_PROJECT_ID} $${HARNESS_GIT_CONNECTOR}' \
		< .harness/sto-scs-pipeline.yaml.template > target/sto-scs-pipeline.yaml
	@echo "Rendered target/sto-scs-pipeline.yaml"
