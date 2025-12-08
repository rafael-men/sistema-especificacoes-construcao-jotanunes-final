# Guia de Deploy no Google Kubernetes Engine (GKE)

Este guia detalha o processo completo de deploy das aplicações **api-monolito** e **frontend-jotanunes** no Google Kubernetes Engine.

## 📋 Pré-requisitos

### 1. Ferramentas Necessárias
- [Google Cloud SDK (gcloud CLI)](https://cloud.google.com/sdk/docs/install)
- [kubectl](https://kubernetes.io/docs/tasks/tools/)
- [Docker](https://docs.docker.com/get-docker/)
- Git

### 2. Conta Google Cloud
- Conta ativa no Google Cloud Platform
- Projeto criado no GCP
- Faturamento habilitado

### 3. APIs do GCP Habilitadas
```bash
# Habilitar APIs necessárias
gcloud services enable container.googleapis.com
gcloud services enable containerregistry.googleapis.com
gcloud services enable compute.googleapis.com
```

---

## 🚀 Passo 1: Configurar Google Cloud

### 1.1 Autenticar no GCP
```bash
gcloud auth login
gcloud config set project YOUR_PROJECT_ID
```

### 1.2 Criar Cluster GKE
```bash
# Criar cluster com autoscaling
gcloud container clusters create jotanunes-cluster \
  --zone=us-central1-a \
  --num-nodes=2 \
  --machine-type=e2-standard-2 \
  --enable-autoscaling \
  --min-nodes=2 \
  --max-nodes=5 \
  --disk-size=20GB \
  --enable-autorepair \
  --enable-autoupgrade

# Obter credenciais do cluster
gcloud container clusters get-credentials jotanunes-cluster --zone=us-central1-a
```

### 1.3 Verificar Conexão
```bash
kubectl cluster-info
kubectl get nodes
```

---

## 🐳 Passo 2: Build e Push das Imagens Docker

### 2.1 Configurar Docker para GCR
```bash
gcloud auth configure-docker
```

### 2.2 Build e Push - API Backend

```bash
cd api-monolito

# Build da imagem
docker build -t gcr.io/impactful-shard-476618-j9/api-monolito:latest .

# Push para Google Container Registry
docker push gcr.io/impactful-shard-476618-j9/api-monolito:latest
```

### 2.3 Build e Push - Frontend

```bash
cd ../Front/FrontEnd-JotaNunes

# Build da imagem
docker build -t gcr.io/YOUR_PROJECT_ID/frontend-jotanunes:latest .

# Push para Google Container Registry
docker push gcr.io/YOUR_PROJECT_ID/frontend-jotanunes:latest
```

### 2.4 Verificar Imagens
```bash
gcloud container images list
```

---

## ⚙️ Passo 3: Configurar Secrets e ConfigMaps

### 3.1 Editar Secrets da API

**IMPORTANTE:** Edite o arquivo `api-monolito/k8s/secret.yaml` com suas credenciais reais:

```yaml
# api-monolito/k8s/secret.yaml
stringData:
  POSTGRES_URL: "sua-url-postgresql"
  POSTGRES_USER: "seu-usuario"
  POSTGRES_PASSWORD: "sua-senha"
  MONGO_URI: "sua-uri-mongodb"
  SECRET: "sua-chave-secreta-jwt"
```

### 3.2 Aplicar Configurações - API Backend

```bash
cd api-monolito/k8s

# Atualizar deployment.yaml com seu PROJECT_ID
sed -i 's/YOUR_PROJECT_ID/seu-projeto-id/g' deployment.yaml

# Aplicar configurações
kubectl apply -f secret.yaml
kubectl apply -f configmap.yaml
kubectl apply -f deployment.yaml
kubectl apply -f service.yaml
kubectl apply -f hpa.yaml
```

### 3.3 Aplicar Configurações - Frontend

```bash
cd ../../Front/FrontEnd-JotaNunes/k8s

# Atualizar deployment.yaml com seu PROJECT_ID
sed -i 's/YOUR_PROJECT_ID/seu-projeto-id/g' deployment.yaml

# Editar configmap.yaml para apontar para o serviço correto do backend
# VITE_API_URL deve apontar para o LoadBalancer IP ou domínio da API

# Aplicar configurações
kubectl apply -f configmap.yaml
kubectl apply -f deployment.yaml
kubectl apply -f service.yaml
kubectl apply -f hpa.yaml
```

---

## 🌐 Passo 4: Configurar Ingress e DNS (Opcional)

### 4.1 Criar IP Estático
```bash
gcloud compute addresses create jotanunes-ip --global
gcloud compute addresses describe jotanunes-ip --global
```

### 4.2 Atualizar Ingress
Edite `Front/FrontEnd-JotaNunes/k8s/ingress.yaml`:
- Substitua `jotanunes.example.com` pelo seu domínio
- Substitua `api.jotanunes.example.com` pelo domínio da API

### 4.3 Aplicar Ingress
```bash
kubectl apply -f Front/FrontEnd-JotaNunes/k8s/ingress.yaml
```

### 4.4 Configurar DNS
Aponte seus domínios para o IP externo do Ingress:
```bash
kubectl get ingress jotanunes-ingress
```

---

## 📊 Passo 5: Verificar Deploy

### 5.1 Verificar Pods
```bash
kubectl get pods
kubectl get deployments
kubectl get services
```

### 5.2 Ver Logs
```bash
# Logs do backend
kubectl logs -l app=api-monolito --tail=100 -f

# Logs do frontend
kubectl logs -l app=frontend-jotanunes --tail=100 -f
```

### 5.3 Obter URLs de Acesso
```bash
# IP Externo da API
kubectl get service api-monolito-service

# IP Externo do Frontend
kubectl get service frontend-service
```

### 5.4 Testar Aplicação
```bash
# Testar API
curl http://<API_EXTERNAL_IP>/actuator/health

# Testar Frontend (navegador)
http://<FRONTEND_EXTERNAL_IP>
```

---

## 🔄 Atualizações e Rollbacks

### Atualizar Aplicação
```bash
# Build nova versão
docker build -t gcr.io/YOUR_PROJECT_ID/api-monolito:v2 .
docker push gcr.io/YOUR_PROJECT_ID/api-monolito:v2

# Atualizar deployment
kubectl set image deployment/api-monolito api-monolito=gcr.io/YOUR_PROJECT_ID/api-monolito:v2

# Acompanhar rollout
kubectl rollout status deployment/api-monolito
```

### Rollback
```bash
# Ver histórico
kubectl rollout history deployment/api-monolito

# Fazer rollback
kubectl rollout undo deployment/api-monolito
```

---

## 📈 Monitoramento

### Ver Métricas de Auto-scaling
```bash
kubectl get hpa
kubectl describe hpa api-monolito-hpa
```

### Escalar Manualmente
```bash
kubectl scale deployment api-monolito --replicas=5
```

### Logs Centralizados (GCP Console)
1. Acesse: https://console.cloud.google.com/logs
2. Filtre por `resource.type="k8s_container"`

---

## 🔒 Segurança

### Usar Google Secret Manager (Recomendado)
Em vez de usar Kubernetes Secrets, considere usar Google Secret Manager:

```bash
# Criar secret
echo -n "sua-senha" | gcloud secrets create postgres-password --data-file=-

# Configurar Workload Identity
gcloud iam service-accounts create k8s-secrets-reader

gcloud secrets add-iam-policy-binding postgres-password \
  --member="serviceAccount:k8s-secrets-reader@YOUR_PROJECT_ID.iam.gserviceaccount.com" \
  --role="roles/secretmanager.secretAccessor"
```

---

## 🧹 Limpeza de Recursos

### Deletar Aplicações
```bash
kubectl delete -f api-monolito/k8s/
kubectl delete -f Front/FrontEnd-JotaNunes/k8s/
```

### Deletar Cluster
```bash
gcloud container clusters delete jotanunes-cluster --zone=us-central1-a
```

### Deletar Imagens
```bash
gcloud container images delete gcr.io/YOUR_PROJECT_ID/api-monolito:latest
gcloud container images delete gcr.io/YOUR_PROJECT_ID/frontend-jotanunes:latest
```

---

## 📁 Estrutura de Arquivos Criados

### API Backend (api-monolito/k8s/)
- `secret.yaml` - Credenciais sensíveis (NÃO commitar no Git!)
- `configmap.yaml` - Configurações não sensíveis
- `deployment.yaml` - Definição do deployment com 2 replicas
- `service.yaml` - LoadBalancer e ClusterIP services
- `hpa.yaml` - Horizontal Pod Autoscaler (2-10 pods)

### Frontend (Front/FrontEnd-JotaNunes/k8s/)
- `configmap.yaml` - Nginx config e variáveis de ambiente
- `deployment.yaml` - Definição do deployment com 2 replicas
- `service.yaml` - LoadBalancer e ClusterIP services
- `hpa.yaml` - Horizontal Pod Autoscaler (2-5 pods)
- `ingress.yaml` - Ingress com SSL e roteamento

---

## 🆘 Troubleshooting

### Pods não iniciam
```bash
kubectl describe pod <pod-name>
kubectl logs <pod-name>
```

### Problemas de conexão com banco
```bash
# Verificar secrets
kubectl get secret api-monolito-secret -o yaml

# Testar conectividade do pod
kubectl exec -it <pod-name> -- curl localhost:13000/actuator/health
```

### Problemas de DNS/Ingress
```bash
kubectl describe ingress jotanunes-ingress
kubectl get events --sort-by=.metadata.creationTimestamp
```

---

## 📚 Recursos Adicionais

- [Documentação GKE](https://cloud.google.com/kubernetes-engine/docs)
- [Kubernetes Best Practices](https://kubernetes.io/docs/concepts/configuration/overview/)
- [Spring Boot on Kubernetes](https://spring.io/guides/gs/spring-boot-kubernetes/)

---

## ✅ Checklist de Deploy

- [ ] Cluster GKE criado
- [ ] Imagens Docker buildadas e pushed para GCR
- [ ] Secrets configurados com credenciais corretas
- [ ] ConfigMaps aplicados
- [ ] Deployments criados e pods rodando
- [ ] Services com IPs externos atribuídos
- [ ] HPA configurado e funcionando
- [ ] Ingress configurado (se aplicável)
- [ ] DNS apontando para IPs corretos (se aplicável)
- [ ] Health checks passando
- [ ] Aplicações acessíveis via navegador
- [ ] Logs sendo coletados corretamente
- [ ] Backups de banco de dados configurados

---

**Desenvolvido para o projeto Jota Nunes - Squad 13**
