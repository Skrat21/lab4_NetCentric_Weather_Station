# Lab 4: Weather Stations Monitoring

```sh
mvn clean package -DskipTests
docker build -f weather-station/Dockerfile -t weather-station:latest .
docker build -f central-station/Dockerfile -t central-station:latest .
kubectl apply -f k8s/00-namespace.yaml
kubectl apply -f k8s/01-configmap.yaml
kubectl apply -f k8s/02-secret.yaml
kubectl apply -f k8s/03-zookeeper.yaml
kubectl apply -f k8s/04-kafka.yaml
kubectl apply -f k8s/05-postgres.yaml
kubectl apply -f k8s/06-central-station.yaml
kubectl apply -f k8s/07-weather-station.yaml
kubectl wait --for=condition=ready pod -l app=postgres -n weather-monitoring --timeout=180s
kubectl wait --for=condition=ready pod -l app=kafka -n weather-monitoring --timeout=180s
kubectl wait --for=condition=ready pod -l app=central-station -n weather-monitoring --timeout=180s
kubectl wait --for=condition=ready pod -l app=weather-station -n weather-monitoring --timeout=180s
kubectl get pods -n weather-monitoring
sleep 60
kubectl logs -n weather-monitoring deployment/central-station --tail=50
kubectl exec -i -n weather-monitoring deployment/postgres -- psql -U weatheruser -d weatherdb -f - < sql/analysis_queries.sql
kubectl exec -n weather-monitoring deployment/kafka -- kafka-console-consumer.sh --bootstrap-server kafka:9092 --topic raining-alerts --from-beginning --max-messages 10 --timeout-ms 5000
```