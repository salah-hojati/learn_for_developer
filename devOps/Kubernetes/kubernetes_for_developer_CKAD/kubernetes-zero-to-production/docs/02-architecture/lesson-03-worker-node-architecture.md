
---
title: Lesson 3 - Controlling Where Pods Run (Scheduling and Taints)
module: 02 Architecture
lesson: 3
status: Complete
tags: [kubernetes, scheduling, kube-scheduler, node-selector, taints, tolerations, labels, affinity]
---

# Lesson 3 - Controlling Where Pods Run (Scheduling and Taints)

## Table of Contents

- [Learning Objectives](#learning-objectives)
- [Prerequisites](#prerequisites)
- [Real-world Motivation](#real-world-motivation)
- [Core Concepts](#core-concepts)
- [Architecture](#architecture)
- [ASCII Diagrams](#ascii-diagrams)
- [Standalone Diagrams](#standalone-diagrams)
- [Hands-on](#hands-on)
- [Commands](#commands)
- [YAML Explanation](#yaml-explanation)
- [Production Notes](#production-notes)
- [Best Practices](#best-practices)
- [Common Mistakes](#common-mistakes)
- [Troubleshooting](#troubleshooting)
- [Interview Questions](#interview-questions)
- [Scenario Questions](#scenario-questions)
- [Quiz](#quiz)
- [Revision](#revision)
- [Cheat Sheet](#cheat-sheet)
- [References](#references)
- [Related Lessons](#related-lessons)
- [Coming Next](#coming-next)

---

## Learning Objectives

By the end of this lesson you will be able to:

- Explain how the kube-scheduler decides where to place a Pod.
- Use Node Selectors and Labels to force Pods onto specific nodes.
- Describe what Taints and Tolerations are and how they work together.
- Debug a Pod stuck in Pending due to scheduling failures.

## Prerequisites

- Completion of Lessons 1 through 6.
- A running Kubernetes cluster with multiple nodes (see setup instructions below).
- kubectl installed and configured.

### Setting Up a Multi-Node kind Cluster

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kind delete cluster

cat <<EOF > kind-multi.yaml
kind: Cluster
apiVersion: kind.x-k8s.io/v1alpha4
nodes:
- role: control-plane
- role: worker
- role: worker
EOF

kind create cluster --config kind-multi.yaml
```

</div>


Verify you have 3 nodes:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl get nodes
```

</div>


## Real-world Motivation

### The Expensive Mistake

Imagine you purchase a specialized server with a massive NVIDIA GPU for Machine Learning training. It costs $10,000 a month to run. You deploy your ML training Pod, but you also deploy a simple Nginx web server. The kube-scheduler sees the web server Pod first and places it on the expensive GPU node because it has the most free CPU. You are now wasting $10,000 a month to host a simple web page.

### The Control Plane Crash

If you don't configure scheduling properly, user applications might land on your Control Plane nodes. If a user app consumes 100% of the CPU on a Control Plane, the API Server becomes unresponsive, and the entire cluster goes dark.

### Why This Exists

Kubernetes needed a way to enforce architectural and hardware constraints.

- **Node Selectors/Affinity:** Allow developers to say, "I only want to run on nodes with this specific label" (Pull).
- **Taints:** Allow cluster administrators to say, "Keep all normal Pods away from this node" (Push).
- **Tolerations:** Allow specific Pods to ignore a node's Taint.

### Real Company Examples

**Waymo (Autonomous Vehicles):** Waymo has node pools with massive GPUs for processing ML training models. Those nodes are tainted `nvidia.com/gpu=true:NoSchedule`. Only the ML training Pods have the toleration to run there. This prevents a simple web frontend Pod from accidentally landing on a $10,000/month GPU node and wasting resources.

## Core Concepts

### Explain Like I'm 12

Imagine an airplane. The flight attendant (Scheduler) looks at passengers (Pods) and assigns them seats (Nodes).

- If you have a standard ticket, you can sit anywhere with an empty seat.
- If you have a VIP card (`nodeSelector`), you say, "I will ONLY sit in First Class." If First Class is full, you wait at the gate forever (Pending).
- Some seats have a "Reserved" sign on them (Taint). Normal passengers can't sit there. But if you have a special VIP pass (Toleration), you are allowed to sit in that reserved seat.

### Explain Like I'm a Junior Engineer

By default, the Kubernetes Scheduler spreads Pods across all available nodes that have enough CPU and memory.

- **Node Selectors** are rules written in the Pod YAML that tell the scheduler which nodes are acceptable.
- **Taints** are a mark put on a Node that says "Keep Pods away from me."
- **Tolerations** are rules written in the Pod YAML that say "I can tolerate that specific Taint, so I am allowed to run there."

### Explain Technically

The kube-scheduler runs a two-phase algorithm:

1. **Filtering:** It filters out nodes that don't meet the Pod's requirements (not enough CPU, missing NodeSelector labels, have Taints the Pod doesn't tolerate).
2. **Scoring:** It ranks the remaining nodes based on priorities (e.g., least requested resources, affinity rules). It picks the highest score and binds the Pod to that node.

### How Kubernetes Implements It Internally

When you create a Pod, it starts in the Pending state. The Scheduler watches the API Server for Pods without a `nodeName`. It runs the filter/score algorithm, then sends a POST request to the API Server to update the Pod's `spec.nodeName` field. Once `nodeName` is set, the kubelet on that node notices the Pod and starts the containers.

### Why Kubernetes Was Designed That Way

The two-phase approach (filter then score) allows Kubernetes to be both precise and flexible. Filtering ensures hard constraints are met (e.g., "must have GPU label"). Scoring allows soft preferences (e.g., "prefer the node with the least load"). This separation keeps the scheduler fast and extensible.

## Architecture

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
[ New Pod arrives (Pending) ]
   |
   v
[ kube-scheduler ]
   |
   +---> 1. Filter: Remove nodes that don't fit.
   |       - Not enough CPU/RAM?
   |       - Missing NodeSelector label?
   |       - Has a Taint the Pod doesn't tolerate?
   |
   +---> 2. Score: Rank the remaining nodes.
   |       - Least requested resources?
   |       - Node Affinity preferences?
   |
   v
[ API Server ] -> Updates Pod with spec.nodeName -> [ Kubelet on chosen Node ]
```

</div>


### Terminology

| Term | Definition |
|------|------------|
| kube-scheduler | The control plane component responsible for assigning Pods to Nodes. |
| nodeSelector | A simple field in Pod spec requiring a node to have specific labels. |
| Taint | A property applied to a node to repel pods. |
| Toleration | A property applied to a pod allowing it to tolerate a node's taint. |
| Node Affinity | A more expressive version of nodeSelector supporting In, NotIn, Exists operators. |
| Pending | The state of a Pod when it has been created but cannot be scheduled to a node. |
| FailedScheduling | An event written by the scheduler when no suitable node is found. |

### How It Works Internally

1. When you create a Pod, it starts in the Pending state.
2. The Scheduler watches the API Server for Pods without a `nodeName`.
3. It runs the filter/score algorithm.
4. If a valid node is found, it sends a POST request to the API Server to set `spec.nodeName`.
5. The kubelet on that node notices the Pod and starts the containers.
6. If no valid node is found, the Pod stays Pending and the Scheduler writes a `FailedScheduling` event.

### Step-by-Step Workflow

1. User creates a Pod with `nodeSelector: disktype: ssd`.
2. API Server saves the Pod to etcd.
3. kube-scheduler notices the Pending Pod.
4. Scheduler Filter Phase: Looks at Node 1 (no label), Node 2 (label `disktype=hdd`), Node 3 (label `disktype=ssd`).
5. Nodes 1 and 2 are filtered out. Node 3 passes.
6. Scheduler binds the Pod to Node 3.
7. kubelet on Node 3 starts the container.

### Lifecycle

| State | Description |
|-------|-------------|
| Creation | Pod is created. Scheduler evaluates constraints. |
| Scheduling | If a valid node is found, Pod is bound. If not, Pod remains Pending. |
| Node Label Change | If a node's label changes, existing Pods are NOT moved. Scheduling is only evaluated at creation time (unless a descheduler is used). |

### Node Selector vs Taints vs Affinity

| Feature | Node Selector | Node Affinity | Taints and Tolerations |
|---------|---------------|---------------|------------------------|
| Mechanism | Pull (Pod wants node) | Pull (Pod wants node) | Push (Node repels Pod) |
| Flexibility | Simple key-value | Supports In, NotIn, Exists | Based on key/value/effect |
| Hard/Soft | Always Hard | Can be Hard (required) or Soft (preferred) | Always Hard (unless NoExecute used) |
| Use Case | Simple targeting | Complex routing rules | Dedicated nodes |

### Common Myths

| Myth | Fact |
|------|------|
| "If I use a NodeSelector and the node dies, Kubernetes will move the Pod to another node." | False. If the Pod strictly requires the label `hardware=highmem`, and no other node has that label, the Pod will stay Pending forever. Kubernetes will not relax the rules to keep your app online. |
| "Taints and Tolerations are the same as Network Policies." | False. Taints are for scheduling, Network Policies are for traffic. |
| "The scheduler considers all nodes every time." | The scheduler filters first, then scores. This keeps it fast even in large clusters. |

## ASCII Diagrams

Mental Model:

- `nodeSelector` is a Magnet: It pulls your Pod toward a specific node.
- Taint is a Repellent: It pushes Pods away from a node.
- Toleration is Bug Spray: It negates the repellent, allowing the Pod to land there.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
[ Node A (Labels: disk=ssd) ]    [ Node B (Taint: gpu=true:NoSchedule) ]
 |                                    |
 v (Pod has nodeSelector: disk=ssd)   v (Pod has Toleration for gpu=true)
[ Pod 1 Lands Here ]                 [ Pod 2 Lands Here ]

[ Pod 3 (No toleration) ] ---> Scheduler refuses to put Pod 3 on Node B.
```

</div>


### Scheduler Flow

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
[ Pod: Pending ]
   |
   v
[ kube-scheduler: Filter Phase ]
   | (Remove nodes with insufficient resources)
   | (Remove nodes missing nodeSelector labels)
   | (Remove nodes with untolerated Taints)
   v
[ kube-scheduler: Score Phase ]
   | (Rank remaining nodes by least requested resources)
   | (Apply affinity preferences)
   v
[ Bind Pod to highest-scored node ]
   |
   v
[ kubelet on chosen node starts containers ]
```

</div>


## Hands-on

### Objective

Create a multi-node cluster, label a node, force a Pod to schedule there, and then intentionally fail scheduling.

### Step 1: Create Multi-Node Kind Cluster

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kind delete cluster

cat <<EOF > kind-multi.yaml
kind: Cluster
apiVersion: kind.x-k8s.io/v1alpha4
nodes:
- role: control-plane
- role: worker
- role: worker
EOF

kind create cluster --config kind-multi.yaml
```

</div>


<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl get nodes
```

</div>


### Step 2: Label a Node

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl label nodes kind-worker2 hardware=highmem
kubectl get nodes --show-labels
```

</div>


### Step 3: Schedule a Pod Using NodeSelector

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
cat <<EOF | kubectl apply -f -
apiVersion: v1
kind: Pod
metadata:
  name: memory-app
spec:
  nodeSelector:
 hardware: highmem
  containers:
  - name: app
 image: busybox:latest
 command: ["sh", "-c", "sleep 3600"]
EOF
```

</div>


<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl get pod memory-app -o wide
```

</div>


Expected: The NODE column shows `kind-worker2`.

### Step 4: Test Taints and Tolerations

Taint the GPU node:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl taint nodes kind-worker2 gpu=true:NoSchedule
```

</div>


Deploy a Pod without toleration:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
cat <<EOF | kubectl apply -f -
apiVersion: v1
kind: Pod
metadata:
  name: no-gpu-app
spec:
  containers:
  - name: app
 image: busybox:latest
 command: ["sh", "-c", "sleep 3600"]
EOF
```

</div>


<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl get pod no-gpu-app -o wide
```

</div>


Expected: The Pod lands on `kind-worker` (not `kind-worker2`).

Deploy a Pod with toleration:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
cat <<EOF | kubectl apply -f -
apiVersion: v1
kind: Pod
metadata:
  name: gpu-app
spec:
  tolerations:
  - key: "gpu"
 operator: "Equal"
 value: "true"
 effect: "NoSchedule"
  containers:
  - name: app
 image: busybox:latest
 command: ["sh", "-c", "sleep 3600"]
EOF
```

</div>


<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl get pod gpu-app -o wide
```

</div>


Expected: The Pod lands on `kind-worker2` (the tainted node).

### Step 5: Debug a Broken Schedule

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
cat <<EOF | kubectl apply -f -
apiVersion: v1
kind: Pod
metadata:
  name: broken-schedule
spec:
  nodeSelector:
 disktype: nvme
  containers:
  - name: app
 image: busybox:latest
 command: ["sh", "-c", "sleep 3600"]
EOF
```

</div>


<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl get pod broken-schedule
kubectl describe pod broken-schedule
```

</div>


The Pod stays Pending. The Events section shows why.

### Step 6: Cleanup

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl delete pod memory-app no-gpu-app gpu-app broken-schedule
kubectl label nodes kind-worker2 hardware-
kubectl taint nodes kind-worker2 gpu=true:NoSchedule-
kind delete cluster --name multi 2>/dev/null; kind delete cluster
```

</div>


## Commands

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
# Add a label to a node
kubectl label nodes <node> <key>=<val>

# Remove a label from a node
kubectl label nodes <node> <key>-

# Show all labels on all nodes
kubectl get nodes --show-labels

# Add a taint to a node
kubectl taint nodes <node> <key>=<val>:NoSchedule

# Remove a taint from a node
kubectl taint nodes <node> <key>=<val>:NoSchedule-

# Check Pod scheduling events
kubectl describe pod <name> | grep -A 5 Events

# Check node taints
kubectl describe node <node> | grep -A 5 Taints
```

</div>


## YAML Explanation

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```yaml
apiVersion: v1
kind: Pod
metadata:
  name: memory-app
spec:
  nodeSelector:
 hardware: highmem
  tolerations:
  - key: "gpu"
 operator: "Equal"
 value: "true"
 effect: "NoSchedule"
  containers:
  - name: app
 image: busybox:latest
 command: ["sh", "-c", "sleep 3600"]
```

</div>


### Field-by-Field Explanation

- `spec.nodeSelector`: A simple key-value pair. The scheduler will only place this Pod on nodes with the matching label.
- `spec.tolerations`: A list of taints this Pod can tolerate. If a node has a matching taint, the Pod is allowed to be scheduled there.
- `tolerations.key`: The taint key to match.
- `tolerations.operator`: `Equal` means the value must match exactly. `Exists` means only the key needs to exist.
- `tolerations.value`: The taint value to match.
- `tolerations.effect`: The taint effect to match (`NoSchedule`, `PreferNoSchedule`, `NoExecute`).

## Production Notes

- **Don't over-constrain.** If you use strict nodeSelector rules and the specific node fails, your Pod will stay Pending forever instead of failing over to another node.
- **Use Taints for dedicated nodes.** Instead of relying on developers to use nodeSelectors to target GPU nodes, Taint the GPU nodes. This prevents developers who forget to add a selector from accidentally landing on the expensive node.
- **Taint the Control Plane.** Control Plane nodes are automatically tainted (`node-role.kubernetes.io/control-plane:NoSchedule`) to prevent user apps from running on them. Never remove this taint in production.
- **Document your Taints.** New engineers deploy a Pod, it stays Pending, and they have no idea why because they didn't know a node was tainted.
- **Use Node Affinity for complex rules.** When nodeSelector is too simple, use Node Affinity with `requiredDuringSchedulingIgnoredDuringExecution` or `preferredDuringSchedulingIgnoredDuringExecution`.

### When to Use / When NOT to Use

**Use Scheduling Rules when:**

- You need to run a Pod on a node with a specific hardware (GPU, SSD).
- You want to dedicate nodes to specific teams or applications.
- You want to keep the Control Plane safe from user workloads.

**Do NOT use strict rules when:**

- Your app is stateless and can run anywhere. Over-constraining makes the cluster fragile. If a node fails, the Pod can't move elsewhere.

### Performance and Security Considerations

**Performance:** Scheduling is a fast operation, but in massive clusters (1,000+ nodes), Node Affinity with complex preferred rules can take CPU time to score all nodes.

**Security:** Do not let developers taint nodes. Taints are an admin-level operation. If a developer could remove a taint, they could run their Pod on the Control Plane and potentially compromise the cluster.

## Best Practices

- Use Taints for dedicated nodes (GPU, monitoring, etc.).
- Document all Taints and Labels in your cluster.
- Don't over-constrain Pods with strict nodeSelectors.
- Keep the Control Plane tainted in production.
- Use Node Affinity for complex scheduling rules.
- Test scheduling rules in a dev cluster before applying to production.
- Monitor for Pending Pods with alerts on `FailedScheduling` events.

## Common Mistakes

| Mistake | Why It Happens | How to Avoid It |
|---------|----------------|-----------------|
| Using Taints without documenting them | New engineers don't know about the taint | Document all Taints in cluster runbooks |
| Misspelled Labels | `disktype` vs `disk-type` | Double-check labels with `kubectl get nodes --show-labels` |
| Over-constraining with nodeSelector | Pod can't failover if node dies | Use soft constraints (Node Affinity preferred) for stateless apps |
| Removing Control Plane taint | Trying to run user apps on CP | Never remove the control-plane taint in production |

## Troubleshooting

**Symptom: Pod stuck in Pending**

Cause: No node matches the Pod's scheduling constraints.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl describe pod <pod-name> | grep -A 10 Events
```

</div>


Look for `FailedScheduling` events. They will explain exactly why (insufficient CPU, taints, selector mismatches).

**Symptom: Pod lands on wrong node**

Cause: Labels or Taints are not configured correctly.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl get nodes --show-labels
kubectl describe node <node> | grep -A 5 Taints
```

</div>


Fix: Verify labels and taints match your scheduling rules.

**Symptom: Taint removed unexpectedly**

Cause: Another engineer removed the taint.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl describe node <node> | grep -A 5 Taints
```

</div>


Fix: Re-apply the taint and document the change.

## Interview Questions

**Q: What component decides which node a Pod runs on?**

A: The kube-scheduler.

**Q: What is the difference between a Taint and a NodeSelector?**

A: A Taint repels Pods from a Node (Push). A NodeSelector pulls a Pod to a specific Node (Pull).

**Q: Why are Control Plane nodes tainted by default?**

A: To prevent user applications from consuming resources on the control plane, which could crash the cluster's API server or etcd.

**Q: If a Pod is stuck in Pending, what is the first command you run to debug it?**

A: `kubectl describe pod <name>`. Look at the Events section for `FailedScheduling` messages, which will say if it was due to insufficient CPU, taints, or selector mismatches.

**Q: You have 3 worker nodes. 2 are standard, 1 has GPUs. How do you ensure only ML pods use the GPU node, and normal web pods never do?**

A: I would Taint the GPU node: `kubectl taint nodes gpu-node dedicated=gpu:NoSchedule`. Then, I would add a toleration to the ML Pods for `dedicated=gpu`. Normal web pods won't have the toleration, so the scheduler will repel them from the GPU node.

**Q: If a Pod has a nodeSelector for a label that doesn't exist, what happens?**

A: The Pod stays Pending forever. Kubernetes will not relax the rules to keep your app online.

## Scenario Questions

**Scenario 1:** You have a Deployment with 3 replicas and a nodeSelector for `disk=ssd`. One of the 3 nodes with the SSD label goes down. What happens to the Pods?

A: The Pods on the failed node become Pending. The other 2 Pods remain running. The failed Pods cannot move to other nodes because those nodes don't have the `disk=ssd` label. This is why over-constraining is dangerous.

**Scenario 2:** You need to drain a node for maintenance. How do you prevent new Pods from being scheduled there?

A: Add a taint: `kubectl taint nodes <node> maintenance=true:NoSchedule`. Existing Pods stay running. New Pods without a toleration won't be scheduled there. After maintenance, remove the taint.

**Scenario 3 (Mini Project - The Dedicated Node):**

Taint one of your worker nodes: `kubectl taint nodes kind-worker dedicated=special:NoSchedule`. Deploy a Pod without a toleration. Verify it lands on the other worker node. Deploy a second Pod with a toleration for `dedicated=special`. Verify it lands on the tainted node. Clean up the taint when done.

## Quiz

1. What does `nodeSelector` do?
   - A. Repels Pods from a node
   - B. Pulls a Pod to a node with a matching label
   - C. Limits CPU usage
   - D. Creates a new node

2. What is the effect of a Taint with `NoSchedule`?
   - A. Existing Pods are evicted
   - B. New Pods without toleration are not scheduled
   - C. The node is shut down
   - D. The node is cordoned

3. What happens if a Pod has a nodeSelector for a label that doesn't exist?
   - A. Pod runs on a random node
   - B. Pod stays Pending
   - C. Pod runs on the control plane
   - D. Pod fails with Error

4. How do you remove a taint from a node?
   - A. `kubectl taint nodes <node> <key>-`
   - B. `kubectl untaint nodes <node> <key>`
   - C. `kubectl delete taint <node> <key>`
   - D. `kubectl label nodes <node> <key>-`

5. Why are Control Plane nodes tainted by default?
   - A. To save resources
   - B. To prevent user apps from running on them
   - C. To improve performance
   - D. To enable monitoring

Answers: 1-B, 2-B, 3-B, 4-A, 5-B.

## Revision

One-minute revision:

- The kube-scheduler decides which node a Pod runs on using Filtering and Scoring.
- `nodeSelector` forces a Pod to only run on nodes with specific labels.
- Taints repel Pods from a Node.
- Tolerations allow Pods to ignore Taints.
- If a Pod cannot be scheduled, it stays in Pending and the Scheduler writes a `FailedScheduling` event explaining exactly why.

Memory trick:

- `nodeSelector`: A VIP pass. "I only enter rooms labeled VIP."
- Taint: A "Keep Out" sign on a node's door.
- Toleration: A key that lets you ignore the "Keep Out" sign.

Key facts:

- `nodeSelector` = Pod demands a specific label.
- Taint = Node says "Keep out".
- Toleration = Pod says "I can go in".
- Failed Scheduling = Pod stays Pending.

## Cheat Sheet

| Command | What it does |
|---------|--------------|
| `kubectl label nodes <node> <key>=<val>` | Adds a label to a node |
| `kubectl label nodes <node> <key>-` | Removes a label from a node |
| `kubectl get nodes --show-labels` | Shows all labels on all nodes |
| `kubectl taint nodes <node> <key>=<val>:NoSchedule` | Adds a taint to a node |
| `kubectl taint nodes <node> <key>=<val>:NoSchedule-` | Removes a taint from a node |
| `kubectl describe pod <name>` | Look for FailedScheduling events |

## References

- [Kubernetes Documentation: Assigning Pods to Nodes](https://kubernetes.io/docs/concepts/scheduling-eviction/assign-pod-node/)
- [Kubernetes Documentation: Taints and Tolerations](https://kubernetes.io/docs/concepts/scheduling-eviction/taint-and-toleration/)
- [Kubernetes Documentation: Node Affinity](https://kubernetes.io/docs/concepts/scheduling-eviction/assign-pod-node/#node-affinity)
- [Kubernetes Documentation: kube-scheduler](https://kubernetes.io/docs/reference/scheduling/kube-scheduler/)
- [Kubernetes Documentation: Descheduler](https://github.com/kubernetes-sigs/descheduler)

## Standalone Diagrams

For a larger, reusable view of the concepts above, see these ASCII diagrams:

- [`02-architecture-control-plane-worker.txt`](../../diagrams/02-architecture-control-plane-worker.txt)  — 02 Architecture Control Plane Worker
- [`control-plane-architecture.txt`](../../diagrams/control-plane-architecture.txt)  — Control Plane Architecture

## Related Lessons

- [Lesson 1 - The Anatomy of a Container](../01-fundamentals/lesson-01-anatomy-of-a-container.md) - containers, namespaces, and cgroups.
- [Module 02 Architecture Index](README.md) - overview of control plane and worker node components.
- [Lesson 6 - Pods, ReplicaSets, and Deployments](../03-workloads/lesson-06-pods-replicasets-and-deployments.md) - how Pods work.
- [Lesson 8 - StatefulSets](../03-workloads/lesson-08-statefulsets.md) - for stateful workloads that need stable identity.
- [Module 12 - Production](../12-production/README.md) - production hardening and capacity planning.

## Coming Next

Now that you understand how the scheduler places Pods, the next lesson covers the Kubernetes API and Controllers, explaining how the control plane watches for changes and reconciles desired state.
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

# **درس ۳ – کنترل محل اجرای Podها در Kubernetes**

## **Scheduling و Taints**

## **فهرست مطالب**

1. اهداف یادگیری
2. پیش‌نیازها
3. انگیزه و کاربرد در دنیای واقعی
4. مفاهیم اصلی
5. معماری
6. نمودارهای ASCII
7. تمرین عملی (Hands-on)
8. دستورات
9. توضیح YAML
10. نکات محیط Production
11. بهترین روش‌ها
12. اشتباهات رایج
13. عیب‌یابی
14. سؤالات مصاحبه
15. سؤالات سناریومحور
16. آزمون
17. مرور درس
18. برگه تقلب
19. منابع
20. درس‌های مرتبط
21. درس بعدی

## **۱. اهداف یادگیری (Learning Objectives)**

در پایان این درس قادر خواهید بود:

- توضیح دهید که `kube-scheduler` چگونه تصمیم می‌گیرد یک Pod روی کدام Node اجرا شود.
- با استفاده از Node Selector و Label، اجرای Podها را روی Nodeهای مشخصی اجباری کنید.
- مفهوم Taint و Toleration و نحوه همکاری آن‌ها را توضیح دهید.
- مشکلات Podهایی را که به دلیل خطاهای زمان‌بندی (Scheduling) در وضعیت Pending باقی می‌مانند، عیب‌یابی کنید.

## **۲. پیش‌نیازها (Prerequisites)**

- تکمیل درس‌های ۱ تا ۶
- داشتن یک کلاستر Kubernetes چندگرهی (Multi-node)
- نصب و پیکربندی kubectl

### **راه‌اندازی یک کلاستر چندگرهی با kind**

ابتدا کلاستر قبلی را حذف کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kind delete cluster
```

</div>


فایل زیر را با نام `kind-multi.yaml` ایجاد کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kind: Cluster
apiVersion: kind.x-k8s.io/v1alpha4
nodes:
- role: control-plane
- role: worker
- role: worker
```

</div>


سپس کلاستر را ایجاد کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kind create cluster --config kind-multi.yaml
```

</div>


برای اطمینان از ایجاد سه Node:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl get nodes
```

</div>


## **۳. انگیزه و کاربرد در دنیای واقعی (Real-world Motivation)**

### **یک اشتباه پرهزینه (The Expensive Mistake)**

تصور کنید یک سرور تخصصی با GPU قدرتمند NVIDIA برای آموزش مدل‌های یادگیری ماشین خریداری کرده‌اید.

هزینه میزبانی این سرور ۱۰ هزار دلار در ماه است.

حالا فرض کنید یک برنامه وب ساده روی همین سرور اجرا شود؛ در حالی که اصلاً به GPU نیاز ندارد!

این کار باعث هدررفتن منابع و هزینه زیادی می‌شود.

### **از کار افتادن Control Plane**

اگر Scheduling را به‌درستی پیکربندی نکنید، ممکن است برنامه‌های کاربران روی Nodeهای مربوط به Control Plane اجرا شوند.

اگر یک برنامه کاربری ۱۰۰ درصد CPU یکی از Nodeهای Control Plane را مصرف کند، API Server ممکن است پاسخ‌گو نباشد و کل کلاستر از دسترس خارج شود.

### **چرا این قابلیت‌ها وجود دارند؟**

Kubernetes به راهکاری برای اعمال محدودیت‌های معماری و سخت‌افزاری نیاز داشت.

سه قابلیت اصلی برای این منظور وجود دارند:

**۱. Node Selectors / Affinity**

به توسعه‌دهندگان اجازه می‌دهند بگویند:

«من فقط می‌خواهم برنامه‌ام روی Nodeهایی اجرا شود که دارای این Label مشخص هستند.»

این روش از سمت Pod به سمت Node عمل می‌کند (Pull).

**۲. Taints**

به مدیران کلاستر اجازه می‌دهند بگویند:

«تمام Podهای معمولی را از این Node دور نگه دارید.»

این روش از سمت Node به سمت Pod عمل می‌کند (Push).

**۳. Tolerations**

به Podهای مشخص اجازه می‌دهند Taint یک Node را تحمل کنند و در صورت وجود سایر شرایط لازم، روی آن اجرا شوند.

### **مثال از شرکت‌های واقعی**

**Waymo (خودروهای خودران):**

شرکت Waymo برای پردازش مدل‌های آموزش یادگیری ماشین، Node Poolهایی با GPUهای قدرتمند دارد.

روی این Nodeها یک Taint تعریف شده است:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
nvidia.com/gpu=true:NoSchedule
```

</div>


فقط Podهای مربوط به آموزش مدل‌های یادگیری ماشین، Toleration مناسب برای این Taint را دارند.

در نتیجه، یک Pod ساده مربوط به Frontend وب نمی‌تواند به‌صورت تصادفی روی یک سرور GPU با هزینه ماهانه ۱۰ هزار دلار اجرا شود و منابع آن را هدر دهد.

## **۴. مفاهیم اصلی (Core Concepts)**

### **توضیح ساده؛ مثل اینکه بخواهیم برای یک کودک ۱۲ ساله توضیح دهیم**

یک هواپیما را تصور کنید.

مهماندار هواپیما (Scheduler) به مسافران (Podها) صندلی اختصاص می‌دهد. صندلی‌ها همان Nodeها هستند.

- اگر بلیت معمولی داشته باشید، می‌توانید روی هر صندلی خالی بنشینید.
- اگر کارت VIP داشته باشید (nodeSelector)، می‌گویید: «من فقط در بخش درجه یک می‌نشینم.» اگر تمام صندلی‌های درجه یک پر باشند، باید منتظر بمانید و وضعیت شما Pending می‌شود.
- بعضی صندلی‌ها علامت «رزرو شده» دارند (Taint). مسافران معمولی اجازه نشستن روی آن‌ها را ندارند.
- اما اگر کارت ویژه‌ای داشته باشید (Toleration)، اجازه دارید روی آن صندلی رزروشده بنشینید.

### **توضیح در سطح یک مهندس Junior**

به‌صورت پیش‌فرض، Kubernetes Scheduler، Podها را بین تمام Nodeهای موجود که CPU و Memory کافی دارند توزیع می‌کند.

**Node Selectors:**

قوانینی هستند که در فایل YAML مربوط به Pod نوشته می‌شوند و به Scheduler می‌گویند کدام Nodeها برای اجرای Pod قابل قبول هستند.

**Taints:**

علامتی هستند که روی یک Node قرار می‌گیرند و مفهوم آن این است:

«Podها از این Node دور بمانند.»

**Tolerations:**

قوانینی هستند که در YAML مربوط به Pod نوشته می‌شوند و می‌گویند:

«من این Taint مشخص را تحمل می‌کنم؛ بنابراین اجازه دارم روی این Node اجرا شوم.»

### **توضیح فنی (Technical Explanation)**

`kube-scheduler` از یک الگوریتم دو مرحله‌ای استفاده می‌کند:

**مرحله اول: Filtering (فیلترکردن)**

Nodeهایی که شرایط موردنیاز Pod را ندارند حذف می‌شوند.

برای مثال:

- CPU کافی ندارند.
- Label موردنیاز NodeSelector را ندارند.
- دارای Taint هستند که Pod آن را تحمل نمی‌کند.

**مرحله دوم: Scoring (امتیازدهی)**

Nodeهای باقی‌مانده بر اساس اولویت‌های مختلف رتبه‌بندی می‌شوند.

برای مثال:

- Nodeای که منابع کمتری از آن درخواست شده است.
- قوانین Affinity.

در نهایت Nodeای که بالاترین امتیاز را کسب کرده است انتخاب می‌شود و Pod به آن اختصاص داده می‌شود.

### **Kubernetes در داخل چگونه این کار را انجام می‌دهد؟**

هنگامی که یک Pod ایجاد می‌کنید، ابتدا در وضعیت `Pending` قرار می‌گیرد.

Scheduler، API Server را برای پیدا کردن Podهایی که فیلد `nodeName` ندارند، بررسی می‌کند.

سپس الگوریتم Filter و Score را اجرا می‌کند.

در ادامه، یک درخواست POST به API Server ارسال می‌کند تا فیلد زیر در مشخصات Pod تنظیم شود:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
spec:
  nodeName: selected-node
```

</div>


پس از تنظیم `nodeName`، سرویس kubelet روی Node انتخاب‌شده متوجه Pod می‌شود و Containerهای آن را اجرا می‌کند.

### **چرا Kubernetes به این شکل طراحی شده است؟**

استفاده از رویکرد دو مرحله‌ای (Filter سپس Score) باعث می‌شود Kubernetes هم دقیق و هم انعطاف‌پذیر باشد.

- Filtering تضمین می‌کند محدودیت‌های اجباری رعایت شوند؛ مثلاً Pod حتماً باید روی Node دارای GPU اجرا شود.
- Scoring امکان اعمال ترجیحات غیرالزامی را فراهم می‌کند؛ مثلاً ترجیح اجرای Pod روی Nodeای که بار کاری کمتری دارد.

این جداسازی باعث می‌شود Scheduler سریع و قابل توسعه باقی بماند.

## **۵. معماری (Architecture)**

نحوه تصمیم‌گیری Scheduler به شکل زیر است:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
[ New Pod arrives (Pending) ]
  |
  v
 [ kube-scheduler ]
  |
  |
  +--------+--------+
  |                 |
  v                 v
  1. Filter          2. Score
  |                 |
  |                 |
  |                 +--> رتبه‌بندی Nodeهای باقی‌مانده
  |                 |
  |                 +--> بررسی منابع درخواستی کمتر
  |                 |
  |                 +--> بررسی Affinity
  |
  +--> حذف Nodeهای نامناسب
  |
  +--> CPU/RAM کافی نیست؟
  |
  +--> Label موردنیاز وجود ندارد؟
  |
  +--> Taint غیرقابل‌تحمل وجود دارد؟
  |
  v
  [ API Server ]
  |
  v
  Updates Pod spec.nodeName
  |
  v
   [ Kubelet on chosen Node ]
```

</div>


### **اصطلاحات مهم (Terminology)**

| اصطلاح           | تعریف                                                                                  |
| ---------------- | -------------------------------------------------------------------------------------- |
| kube-scheduler   | مؤلفه Control Plane که مسئول اختصاص Podها به Nodeها است.                               |
| nodeSelector     | یک فیلد ساده در spec مربوط به Pod که وجود Labelهای مشخص روی Node را الزامی می‌کند.     |
| Taint            | ویژگی‌ای که روی Node اعمال می‌شود تا Podها را از آن دور نگه دارد.                      |
| Toleration       | ویژگی‌ای که روی Pod اعمال می‌شود و به آن اجازه می‌دهد Taint یک Node را تحمل کند.       |
| Node Affinity    | نسخه پیشرفته‌تر nodeSelector که از عملگرهایی مانند In، NotIn و Exists پشتیبانی می‌کند. |
| Pending          | وضعیت Podی که ایجاد شده اما هنوز روی هیچ Nodeای زمان‌بندی نشده است.                    |
| FailedScheduling | رویدادی که Scheduler هنگام پیدا نکردن Node مناسب ثبت می‌کند.                           |

### **نحوه عملکرد داخلی (How It Works Internally)**

1. یک Pod ایجاد می‌کنید. ابتدا در وضعیت `Pending` قرار می‌گیرد.
2. Scheduler، API Server را برای یافتن Podهایی که `nodeName` ندارند، بررسی می‌کند.
3. الگوریتم Filter و Score اجرا می‌شود.
4. اگر Node مناسبی پیدا شود، Scheduler درخواست POST به API Server ارسال می‌کند تا `spec.nodeName` تنظیم شود.
5. kubelet روی Node انتخاب‌شده متوجه Pod می‌شود و Containerهای آن را اجرا می‌کند.
6. اگر هیچ Node مناسبی پیدا نشود، Pod در وضعیت `Pending` باقی می‌ماند و Scheduler یک رویداد `FailedScheduling` ثبت می‌کند.

### **گردش کار مرحله‌به‌مرحله (Step-by-Step Workflow)**

فرض کنید کاربر یک Pod با NodeSelector زیر ایجاد می‌کند:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
nodeSelector:
  disktype: ssd
```

</div>


مراحل:

1. API Server، Pod را در etcd ذخیره می‌کند.
2. kube-scheduler متوجه Pod در وضعیت Pending می‌شود.
3. مرحله Filter مربوط به Scheduler آغاز می‌شود.

فرض کنید سه Node داریم:

| Node   | Label               | نتیجه          |
| ------ | ------------------- | -------------- |
| Node 1 | فاقد Label موردنیاز | حذف می‌شود     |
| Node 2 | `disktype=hdd`      | حذف می‌شود     |
| Node 3 | `disktype=ssd`      | پذیرفته می‌شود |

4. Nodeهای ۱ و ۲ حذف می‌شوند.
5. Node شماره ۳ شرایط لازم را دارد.
6. Scheduler، Pod را به Node شماره ۳ اختصاص می‌دهد.
7. kubelet روی Node شماره ۳، Container را اجرا می‌کند.

### **چرخه عمر (Lifecycle)**

| وضعیت             | توضیح                                                                                                                                                      |
| ----------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Creation          | Pod ایجاد می‌شود و Scheduler محدودیت‌های آن را بررسی می‌کند.                                                                                               |
| Scheduling        | اگر Node مناسبی پیدا شود، Pod به آن اختصاص داده می‌شود؛ در غیر این صورت Pending باقی می‌ماند.                                                              |
| Node Label Change | اگر Label یک Node تغییر کند، Podهای موجود به Node دیگری منتقل نمی‌شوند. Scheduling فقط هنگام ایجاد Pod بررسی می‌شود؛ مگر اینکه از Descheduler استفاده شود. |

### **مقایسه Node Selector، Taints و Affinity**

| ویژگی        | Node Selector              | Node Affinity                  | Taints و Tolerations                                                       |
| ------------ | -------------------------- | ------------------------------ | -------------------------------------------------------------------------- |
| مکانیزم      | Pull؛ Pod یک Node می‌خواهد | Pull؛ Pod یک Node می‌خواهد     | Push؛ Node، Pod را دور می‌کند                                              |
| انعطاف‌پذیری | ساده و مبتنی بر Key-Value  | پشتیبانی از In، NotIn و Exists | مبتنی بر Key، Value و Effect                                               |
| سخت‌گیری     | همیشه اجباری               | می‌تواند اجباری یا ترجیحی باشد | در حالت NoSchedule محدودیت اجباری برای Podهای فاقد Toleration ایجاد می‌کند |
| کاربرد       | انتخاب ساده Node           | قوانین پیچیده مسیریابی         | اختصاص Node به کاربردهای خاص                                               |

### **باورهای اشتباه رایج (Common Myths)**

**باور اشتباه اول:**

«اگر از NodeSelector استفاده کنم و Node از کار بیفتد، Kubernetes، Pod را به Node دیگری منتقل می‌کند.»

نادرست

فرض کنید Pod شما الزام دارد روی Node دارای Label زیر اجرا شود:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
hardware: highmem
```

</div>


اگر Node از کار بیفتد و هیچ Node دیگری این Label را نداشته باشد، Pod برای همیشه در وضعیت Pending باقی می‌ماند.

Kubernetes برای آنلاین نگه‌داشتن برنامه، قوانین شما را نادیده نمی‌گیرد.

**باور اشتباه دوم:**

«Taints و Tolerations همان Network Policies هستند.»

نادرست

- Taints و Tolerations برای کنترل Scheduling استفاده می‌شوند.
- Network Policies برای کنترل ترافیک شبکه هستند.

**باور اشتباه سوم:**

«Scheduler در هر بار اجرا تمام Nodeها را بدون فیلتر بررسی می‌کند.»

این تصور صحیح نیست.

Scheduler ابتدا Filtering و سپس Scoring را انجام می‌دهد. این کار باعث حفظ سرعت آن حتی در کلاسترهای بزرگ می‌شود.

## **۶. نمودارهای ASCII**

### **مدل ذهنی (Mental Model)**

برای به‌خاطرسپردن این سه مفهوم:

- `nodeSelector` مانند آهنربا است؛ Pod را به سمت Node مشخصی می‌کشد.
- `Taint` مانند ماده دفع‌کننده است؛ Podها را از Node دور می‌کند.
- `Toleration` مانند اسپری ضدحشره معکوس عمل می‌کند؛ اثر ماده دفع‌کننده را برای Pod موردنظر خنثی می‌کند.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
[ Node A (Labels: disk=ssd) ]
  |
  |
  v
   Pod has nodeSelector:
 disk=ssd
  |
  v
 [ Pod 1 Lands Here ]


[ Node B (Taint: gpu=true:NoSchedule) ]
  |
  |
  v
   Pod has Toleration:
 gpu=true
  |
  v
 [ Pod 2 Lands Here ]
```

</div>


اما:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
[ Pod 3 (No toleration) ]
 |
 v
Scheduler refuses to put Pod 3 on Node B.
```

</div>


### **جریان کاری Scheduler**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
 [ Pod: Pending ]
  |
  v
 [ kube-scheduler: Filter Phase ]
  |
  +--> حذف Nodeهایی که منابع کافی ندارند
  |
  +--> حذف Nodeهایی که Label موردنیاز را ندارند
  |
  +--> حذف Nodeهایی که Taint غیرقابل‌تحمل دارند
  |
  v
  [ kube-scheduler: Score Phase ]
  |
  +--> رتبه‌بندی Nodeها بر اساس منابع درخواستی
  |
  +--> اعمال ترجیحات Affinity
  |
  v
 [ Bind Pod to highest-scored node ]
  |
  v
 [ kubelet on chosen node starts containers ]
```

</div>


## **۷. تمرین عملی (Hands-on)**

### **هدف**

در این تمرین می‌خواهیم:

- یک کلاستر چندگرهی ایجاد کنیم.
- به یک Node، Label اختصاص دهیم.
- Pod را مجبور کنیم روی همان Node اجرا شود.
- سپس عمداً باعث شکست Scheduling شویم.

### **مرحله اول: ایجاد کلاستر چندگرهی kind**

ابتدا کلاستر قبلی را حذف کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kind delete cluster
```

</div>


فایل `kind-multi.yaml` را ایجاد کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kind: Cluster
apiVersion: kind.x-k8s.io/v1alpha4
nodes:
- role: control-plane
- role: worker
- role: worker
```

</div>


کلاستر را ایجاد کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kind create cluster --config kind-multi.yaml
```

</div>


Nodeها را بررسی کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl get nodes
```

</div>


### **مرحله دوم: اختصاص Label به یک Node**

دستور زیر را اجرا کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl label nodes kind-worker2 hardware=highmem
```

</div>


برای مشاهده Labelها:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl get nodes --show-labels
```

</div>


با این دستور، Label زیر به Node موردنظر اضافه می‌شود:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
hardware=highmem
```

</div>


### **مرحله سوم: زمان‌بندی Pod با استفاده از NodeSelector**

دستور زیر را اجرا کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
cat <<EOF | kubectl apply -f -
apiVersion: v1
kind: Pod
metadata:
  name: memory-app
spec:
  nodeSelector:
 hardware: highmem
  containers:
  - name: app
 image: busybox:latest
 command: ["sh", "-c", "sleep 3600"]
EOF
```

</div>


برای بررسی محل اجرای Pod:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl get pod memory-app -o wide
```

</div>


**خروجی مورد انتظار:**

در ستون `NODE` باید مقدار زیر را مشاهده کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kind-worker2
```

</div>


یعنی Pod فقط روی Node دارای Label موردنظر اجرا شده است.

### **مرحله چهارم: آزمایش Taints و Tolerations**

ابتدا روی Node مربوط به GPU یک Taint اعمال کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl taint nodes kind-worker2 gpu=true:NoSchedule
```

</div>


اکنون یک Pod بدون Toleration ایجاد کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
cat <<EOF | kubectl apply -f -
apiVersion: v1
kind: Pod
metadata:
  name: no-gpu-app
spec:
  containers:
  - name: app
 image: busybox:latest
 command: ["sh", "-c", "sleep 3600"]
EOF
```

</div>


وضعیت آن را بررسی کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl get pod no-gpu-app -o wide
```

</div>


**خروجی مورد انتظار:**

Pod روی `kind-worker` اجرا می‌شود، نه روی `kind-worker2`.

دلیل آن وجود Taint روی Node شماره ۲ است.

حالا یک Pod با Toleration ایجاد کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
cat <<EOF | kubectl apply -f -
apiVersion: v1
kind: Pod
metadata:
  name: gpu-app
spec:
  tolerations:
  - key: "gpu"
 operator: "Equal"
 value: "true"
 effect: "NoSchedule"
  containers:
  - name: app
 image: busybox:latest
 command: ["sh", "-c", "sleep 3600"]
EOF
```

</div>


وضعیت آن را بررسی کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl get pod gpu-app -o wide
```

</div>


**خروجی مورد انتظار:**

این Pod روی `kind-worker2` اجرا می‌شود؛ یعنی همان Nodeای که دارای Taint است.

زیرا Pod دارای Toleration مناسب است.

### **مرحله پنجم: عیب‌یابی یک Scheduling خراب**

حالا یک Pod ایجاد کنید که به Labelای نیاز دارد که وجود ندارد:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
cat <<EOF | kubectl apply -f -
apiVersion: v1
kind: Pod
metadata:
  name: broken-schedule
spec:
  nodeSelector:
 disktype: nvme
  containers:
  - name: app
 image: busybox:latest
 command: ["sh", "-c", "sleep 3600"]
EOF
```

</div>


وضعیت Pod را بررسی کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl get pod broken-schedule
```

</div>


سپس:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl describe pod broken-schedule
```

</div>


Pod در وضعیت `Pending` باقی می‌ماند.

در قسمت Events می‌توانید دلیل این اتفاق را مشاهده کنید.

### **مرحله ششم: پاک‌سازی (Cleanup)**

ابتدا Podها را حذف کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl delete pod memory-app no-gpu-app gpu-app broken-schedule
```

</div>


Label را حذف کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl label nodes kind-worker2 hardware-
```

</div>


Taint را حذف کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl taint nodes kind-worker2 gpu=true:NoSchedule-
```

</div>


در نهایت کلاستر را حذف کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kind delete cluster --name multi 2>/dev/null; kind delete cluster
```

</div>


## **۸. دستورات مهم (Commands)**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
# اضافه‌کردن Label به یک Node
kubectl label nodes <node> <key>=<val>

# حذف Label از یک Node
kubectl label nodes <node> <key>-

# نمایش تمام Labelهای تمام Nodeها
kubectl get nodes --show-labels

# اضافه‌کردن Taint به یک Node
kubectl taint nodes <node> <key>=<val>:NoSchedule

# حذف Taint از یک Node
kubectl taint nodes <node> <key>=<val>:NoSchedule-

# بررسی رویدادهای مربوط به Scheduling یک Pod
kubectl describe pod <name> | grep -A 5 Events

# بررسی Taintهای یک Node
kubectl describe node <node> | grep -A 5 Taints
```

</div>


## **۹. توضیح YAML**

فایل YAML زیر را بررسی کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
apiVersion: v1
kind: Pod
metadata:
  name: memory-app
spec:
  nodeSelector:
 hardware: highmem

  tolerations:
  - key: "gpu"
 operator: "Equal"
 value: "true"
 effect: "NoSchedule"

  containers:
  - name: app
 image: busybox:latest
 command: ["sh", "-c", "sleep 3600"]
```

</div>


### **توضیح فیلد به فیلد**

**۱.&#x20;**`spec.nodeSelector`

یک جفت Key-Value ساده است.

Scheduler، Pod را فقط روی Nodeهایی قرار می‌دهد که Label موردنظر را داشته باشند.

در این مثال:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
nodeSelector:
  hardware: highmem
```

</div>


یعنی Pod فقط روی Nodeهایی اجرا می‌شود که دارای Label زیر باشند:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
hardware=highmem
```

</div>


**۲.&#x20;**`spec.tolerations`

فهرستی از Taintهایی است که Pod می‌تواند تحمل کند.

اگر یک Node دارای Taint منطبق باشد، Pod اجازه خواهد داشت روی آن زمان‌بندی شود.

**۳.&#x20;**`tolerations.key`

کلید Taintای که باید با آن مطابقت داشته باشد.

**۴.&#x20;**`tolerations.operator`

نوع مقایسه را مشخص می‌کند:

- `Equal`: مقدار باید دقیقاً مطابقت داشته باشد.
- `Exists`: فقط وجود Key اهمیت دارد و نیازی به تطابق Value نیست.

**۵.&#x20;**`tolerations.value`

مقدار Taintای که باید با آن مطابقت داشته باشد.

**۶.&#x20;**`tolerations.effect`

نوع اثر Taint را مشخص می‌کند:

- `NoSchedule`
- `PreferNoSchedule`
- `NoExecute`

## **۱۰. نکات محیط Production**

### **۱. محدودیت‌های بیش‌ازحد ایجاد نکنید (Don't Over-constrain)**

اگر از قوانین سخت‌گیرانه NodeSelector استفاده کنید و Node مشخص‌شده از کار بیفتد، Pod شما در وضعیت Pending باقی می‌ماند.

در این شرایط Kubernetes نمی‌تواند Pod را به Node دیگری منتقل کند.

### **۲. برای Nodeهای اختصاصی از Taint استفاده کنید**

به‌جای اینکه صرفاً به توسعه‌دهندگان اعتماد کنید که برای انتخاب Nodeهای GPU از NodeSelector استفاده کنند، روی Nodeهای GPU، Taint قرار دهید.

این کار مانع می‌شود توسعه‌دهنده‌ای که فراموش کرده NodeSelector را اضافه کند، به‌صورت تصادفی برنامه خود را روی Node گران‌قیمت GPU اجرا کند.

### **۳. روی Control Plane، Taint را حفظ کنید**

Nodeهای Control Plane به‌صورت خودکار دارای Taint زیر هستند:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
node-role.kubernetes.io/control-plane:NoSchedule
```

</div>


این Taint مانع اجرای برنامه‌های معمولی کاربران روی Control Plane می‌شود.

هرگز این Taint را در محیط Production حذف نکنید.

### **۴. Taintهای خود را مستند کنید**

فرض کنید یک مهندس جدید Podای Deploy می‌کند، اما Pod در وضعیت Pending باقی می‌ماند.

اگر او نداند که یک Node دارای Taint است، نمی‌تواند دلیل مشکل را تشخیص دهد.

بنابراین تمام Taintها را مستند کنید.

### **۵. برای قوانین پیچیده از Node Affinity استفاده کنید**

وقتی NodeSelector پاسخ‌گوی نیازهای شما نیست، از Node Affinity استفاده کنید.

دو حالت مهم آن عبارت‌اند از:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
requiredDuringSchedulingIgnoredDuringExecution
```

</div>


و:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
preferredDuringSchedulingIgnoredDuringExecution
```

</div>


اولی یک شرط اجباری است و دومی یک ترجیح در زمان Scheduling محسوب می‌شود.

## **۱۱. چه زمانی از Scheduling Rules استفاده کنیم؟**

### **موارد استفاده**

از قوانین Scheduling در شرایط زیر استفاده کنید:

- زمانی که باید Pod روی Node دارای سخت‌افزار مشخصی مانند GPU یا SSD اجرا شود.
- زمانی که می‌خواهید Nodeها را به تیم‌ها یا برنامه‌های خاص اختصاص دهید.
- زمانی که می‌خواهید Control Plane را از بار کاری برنامه‌های کاربران محافظت کنید.

### **چه زمانی از قوانین سخت‌گیرانه استفاده نکنیم؟**

اگر برنامه شما Stateless است و می‌تواند روی هر Nodeای اجرا شود، از ایجاد محدودیت‌های بیش‌ازحد خودداری کنید.

چنین محدودیت‌هایی باعث شکننده‌شدن کلاستر می‌شوند.

اگر یک Node از کار بیفتد، Pod نمی‌تواند به Node دیگری منتقل شود.

## **۱۲. ملاحظات عملکرد و امنیت (Performance and Security)**

### **عملکرد (Performance)**

عملیات Scheduling معمولاً سریع است.

اما در کلاسترهای بسیار بزرگ با بیش از ۱۰۰۰ Node، استفاده از قوانین پیچیده Node Affinity از نوع Preferred می‌تواند برای امتیازدهی به تمام Nodeها زمان CPU قابل‌توجهی مصرف کند.

### **امنیت (Security)**

به توسعه‌دهندگان اجازه ندهید Nodeها را Taint کنند یا Taintهای آن‌ها را حذف کنند.

اعمال Taint یک عملیات در سطح مدیر کلاستر است.

اگر یک توسعه‌دهنده بتواند Taint را حذف کند، ممکن است Pod خود را روی Control Plane اجرا کند و احتمالاً امنیت یا پایداری کلاستر را به خطر بیندازد.

## **۱۳. بهترین روش‌ها (Best Practices)**

- برای Nodeهای اختصاصی مانند GPU و Monitoring از Taint استفاده کنید.
- تمام Taintها و Labelهای کلاستر را مستند کنید.
- با استفاده از NodeSelector محدودیت‌های بیش‌ازحد برای Podها ایجاد نکنید.
- در Production، Taint مربوط به Control Plane را حفظ کنید.
- برای قوانین پیچیده Scheduling از Node Affinity استفاده کنید.
- قبل از اعمال قوانین Scheduling در Production، آن‌ها را در کلاستر Dev آزمایش کنید.
- برای Podهای Pending هشدار تنظیم کنید و رویدادهای FailedScheduling را مانیتور کنید.

## **۱۴. اشتباهات رایج (Common Mistakes)**

| اشتباه                           | دلیل وقوع                                                          | راه جلوگیری                                                                 |
| -------------------------------- | ------------------------------------------------------------------ | --------------------------------------------------------------------------- |
| استفاده از Taint بدون مستندسازی  | مهندسان جدید از وجود Taint اطلاع ندارند.                           | تمام Taintها را در مستندات عملیاتی کلاستر ثبت کنید.                         |
| اشتباه تایپی در Label            | مثلاً `disktype` به‌جای `disk-type`                                | Labelها را با دستور `kubectl get nodes --show-labels` بررسی کنید.           |
| محدودیت بیش‌ازحد با NodeSelector | در صورت از کار افتادن Node، Pod نمی‌تواند به Node دیگری منتقل شود. | برای برنامه‌های Stateless از محدودیت‌های ترجیحی Node Affinity استفاده کنید. |
| حذف Taint مربوط به Control Plane | تلاش برای اجرای برنامه‌های کاربران روی Control Plane               | هرگز Taint مربوط به Control Plane را در Production حذف نکنید.               |

## **۱۵. عیب‌یابی (Troubleshooting)**

### **مشکل اول: Pod در وضعیت Pending باقی مانده است**

**علت:**

هیچ Nodeای با محدودیت‌های Scheduling مربوط به Pod مطابقت ندارد.

برای بررسی:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl describe pod <pod-name> | grep -A 10 Events
```

</div>


به دنبال رویدادهای `FailedScheduling` باشید.

این رویدادها دقیقاً توضیح می‌دهند مشکل چیست:

- CPU کافی وجود ندارد.
- Taint غیرقابل‌تحمل وجود دارد.
- Labelهای NodeSelector مطابقت ندارند.

### **مشکل دوم: Pod روی Node اشتباهی اجرا می‌شود**

**علت:**

Labelها یا Taintها به‌درستی پیکربندی نشده‌اند.

برای بررسی:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl get nodes --show-labels
```

</div>


و:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl describe node <node> | grep -A 5 Taints
```

</div>


**راه‌حل:**

بررسی کنید Labelها و Taintها با قوانین Scheduling شما مطابقت داشته باشند.

### **مشکل سوم: Taint به‌صورت غیرمنتظره حذف شده است**

**علت:**

مهندس دیگری Taint را حذف کرده است.

برای بررسی:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl describe node <node> | grep -A 5 Taints
```

</div>


**راه‌حل:**

Taint را مجدداً اعمال کنید و تغییر ایجادشده را مستند کنید.

## **۱۶. سؤالات مصاحبه (Interview Questions)**

### **سؤال ۱: کدام مؤلفه تصمیم می‌گیرد یک Pod روی کدام Node اجرا شود؟**

**پاسخ:**

مؤلفه `kube-scheduler` مسئول این تصمیم است.

### **سؤال ۲: تفاوت Taint و NodeSelector چیست؟**

**پاسخ:**

Taint، Podها را از یک Node دور می‌کند (Push).

اما NodeSelector، Pod را به سمت یک Node مشخص هدایت می‌کند (Pull).

### **سؤال ۳: چرا Nodeهای Control Plane به‌صورت پیش‌فرض Taint دارند؟**

**پاسخ:**

برای جلوگیری از مصرف منابع Control Plane توسط برنامه‌های کاربران.

زیرا ممکن است این برنامه‌ها باعث از کار افتادن API Server یا etcd شوند و کل کلاستر را مختل کنند.

### **سؤال ۴: اگر یک Pod در وضعیت Pending گیر کند، اولین دستوری که برای عیب‌یابی اجرا می‌کنید چیست؟**

**پاسخ:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl describe pod <name>
```

</div>


قسمت Events را بررسی می‌کنم تا پیام‌های `FailedScheduling` را پیدا کنم.

این پیام‌ها مشخص می‌کنند مشکل ناشی از کدام مورد است:

- کمبود CPU
- وجود Taint
- عدم تطابق Labelها

### **سؤال ۵: سه Worker Node دارید. دو Node معمولی هستند و یک Node دارای GPU است. چگونه تضمین می‌کنید فقط Podهای مربوط به Machine Learning از GPU استفاده کنند و Podهای معمولی وب هرگز روی آن اجرا نشوند؟**

**پاسخ:**

ابتدا روی Node مربوط به GPU یک Taint اعمال می‌کنم:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl taint nodes gpu-node dedicated=gpu:NoSchedule
```

</div>


سپس برای Podهای مربوط به Machine Learning یک Toleration تعریف می‌کنم:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
tolerations:
- key: "dedicated"
  operator: "Equal"
  value: "gpu"
  effect: "NoSchedule"
```

</div>


Podهای معمولی وب این Toleration را ندارند؛ بنابراین Scheduler آن‌ها را از Node دارای GPU دور نگه می‌دارد.

### **سؤال ۶: اگر یک Pod دارای NodeSelector باشد که Label موردنظر آن وجود ندارد، چه اتفاقی می‌افتد؟**

**پاسخ:**

Pod در وضعیت Pending باقی می‌ماند.

Kubernetes قوانین تعیین‌شده را برای آنلاین نگه‌داشتن برنامه نادیده نمی‌گیرد.

## **۱۷. سؤالات سناریومحور (Scenario Questions)**

### **سناریو ۱: از کار افتادن Node دارای SSD**

یک Deployment با سه Replica دارید که NodeSelector آن به شکل زیر تنظیم شده است:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
nodeSelector:
  disk: ssd
```

</div>


یکی از سه Node دارای Label مربوط به SSD از کار می‌افتد.

چه اتفاقی برای Podها می‌افتد؟

**پاسخ:**

Podهای موجود روی Node ازکارافتاده به وضعیت Pending می‌روند.

دو Pod دیگر که روی Nodeهای سالم هستند، به اجرای خود ادامه می‌دهند.

Podهای ناموفق نمی‌توانند روی Nodeهای دیگر اجرا شوند، زیرا آن Nodeها Label زیر را ندارند:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
disk=ssd
```

</div>


این مثال نشان می‌دهد چرا ایجاد محدودیت‌های بیش‌ازحد خطرناک است.

### **سناریو ۲: آماده‌سازی Node برای تعمیر و نگهداری**

شما باید یک Node را برای انجام عملیات تعمیر و نگهداری (Maintenance) از سرویس خارج کنید.

چگونه مانع زمان‌بندی Podهای جدید روی آن می‌شوید؟

**پاسخ:**

یک Taint به Node اضافه می‌کنم:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl taint nodes <node> maintenance=true:NoSchedule
```

</div>


Podهای موجود به اجرای خود ادامه می‌دهند.

اما Podهای جدیدی که Toleration مناسب ندارند، روی این Node زمان‌بندی نمی‌شوند.

پس از پایان عملیات تعمیر و نگهداری، Taint را حذف می‌کنم.

### **سناریو ۳: پروژه کوچک – Node اختصاصی (Dedicated Node)**

یک Worker Node را با دستور زیر Taint کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl taint nodes kind-worker dedicated=special:NoSchedule
```

</div>


سپس:

1. یک Pod بدون Toleration ایجاد کنید.
2. بررسی کنید که Pod روی Worker Node دیگر اجرا شود.
3. یک Pod دوم با Toleration مربوط به `dedicated=special` ایجاد کنید.
4. بررسی کنید که Pod دوم روی Node دارای Taint اجرا شود.
5. در پایان Taint را حذف کنید.

## **۱۸. آزمون (Quiz)**

### **سؤال ۱: nodeSelector چه کاری انجام می‌دهد؟**

A. Podها را از یک Node دور می‌کند.

B. Pod را به سمت Node دارای Label منطبق هدایت می‌کند.

C. مصرف CPU را محدود می‌کند.

D. یک Node جدید ایجاد می‌کند.

### **سؤال ۲: اثر Taint با نوع NoSchedule چیست؟**

A. Podهای موجود از Node خارج می‌شوند.

B. Podهای جدید بدون Toleration روی Node زمان‌بندی نمی‌شوند.

C. Node خاموش می‌شود.

D. Node به حالت Cordoned درمی‌آید.

### **سؤال ۳: اگر یک Pod دارای NodeSelector باشد که Label موردنظر آن وجود ندارد، چه اتفاقی می‌افتد؟**

A. Pod روی یک Node تصادفی اجرا می‌شود.

B. Pod در وضعیت Pending باقی می‌ماند.

C. Pod روی Control Plane اجرا می‌شود.

D. Pod با خطای Error متوقف می‌شود.

### **سؤال ۴: چگونه یک Taint را از Node حذف می‌کنید؟**

A.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl taint nodes <node> <key>-
```

</div>


B.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl untaint nodes <node> <key>
```

</div>


C.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl delete taint <node> <key>
```

</div>


D.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl label nodes <node> <key>-
```

</div>


### **سؤال ۵: چرا Nodeهای Control Plane به‌صورت پیش‌فرض Taint دارند؟**

A. برای صرفه‌جویی در منابع.

B. برای جلوگیری از اجرای برنامه‌های کاربران روی آن‌ها.

C. برای بهبود عملکرد.

D. برای فعال‌کردن Monitoring.

**پاسخ‌های صحیح:**

| سؤال | پاسخ |
| ---- | ---- |
| ۱    | B    |
| ۲    | B    |
| ۳    | B    |
| ۴    | A    |
| ۵    | B    |

## **۱۹. مرور درس (Revision)**

### **مرور یک‌دقیقه‌ای**

- `kube-scheduler` با استفاده از دو مرحله Filtering و Scoring تصمیم می‌گیرد یک Pod روی کدام Node اجرا شود.
- `nodeSelector` اجرای Pod را به Nodeهایی که دارای Label مشخصی هستند محدود می‌کند.
- `Taints`، Podها را از یک Node دور می‌کنند.
- `Tolerations` به Pod اجازه می‌دهند Taintها را تحمل کنند.
- اگر Pod قابل زمان‌بندی نباشد، در وضعیت Pending باقی می‌ماند و Scheduler یک رویداد FailedScheduling ثبت می‌کند که دلیل مشکل را توضیح می‌دهد.

### **ترفندهای به‌خاطرسپاری (Memory Trick)**

- **nodeSelector:** مانند کارت VIP است؛ «من فقط وارد اتاق‌هایی می‌شوم که برچسب VIP دارند.»
- **Taint:** مانند تابلوی «ورود ممنوع» روی در یک Node است.
- **Toleration:** مانند کلیدی است که اجازه می‌دهد تابلوی «ورود ممنوع» را نادیده بگیرید.

### **نکات کلیدی**

| مفهوم            | معنی                                 |
| ---------------- | ------------------------------------ |
| nodeSelector     | Pod یک Label مشخص را درخواست می‌کند. |
| Taint            | Node می‌گوید: «دور بمان!»            |
| Toleration       | Pod می‌گوید: «من اجازه ورود دارم.»   |
| FailedScheduling | Pod در وضعیت Pending باقی می‌ماند.   |

## **۲۰. برگه تقلب (Cheat Sheet)**

| دستور                                                | کاربرد                           |
| ---------------------------------------------------- | -------------------------------- |
| `kubectl label nodes <node> <key>=<val>`             | اضافه‌کردن Label به Node         |
| `kubectl label nodes <node> <key>-`                  | حذف Label از Node                |
| `kubectl get nodes --show-labels`                    | نمایش تمام Labelهای Nodeها       |
| `kubectl taint nodes <node> <key>=<val>:NoSchedule`  | اضافه‌کردن Taint به Node         |
| `kubectl taint nodes <node> <key>=<val>:NoSchedule-` | حذف Taint از Node                |
| `kubectl describe pod <name>`                        | بررسی رویدادهای FailedScheduling |

## **۲۱. منابع (References)**

- مستندات Kubernetes: Assigning Pods to Nodes
- مستندات Kubernetes: Taints and Tolerations
- مستندات Kubernetes: Node Affinity
- مستندات Kubernetes: kube-scheduler
- مستندات Kubernetes: Descheduler

## **۲۲. نمودارهای مستقل (Standalone Diagrams)**

برای مشاهده نمودارهای ASCII بزرگ‌تر و قابل استفاده مجدد، فایل‌های زیر را بررسی کنید:

- `02-architecture-control-plane-worker.txt` – معماری Control Plane و Worker
- `control-plane-architecture.txt` – معماری Control Plane

## **۲۳. درس‌های مرتبط (Related Lessons)**

- **درس ۱:** ساختار داخلی Container؛ شامل Containerها، Namespaceها و cgroups.
- **ماژول ۰۲ – Architecture Index:** مروری بر اجزای Control Plane و Worker Node.
- **درس ۶:** Pods، ReplicaSets و Deployments؛ نحوه عملکرد Podها.
- **درس ۸:** StatefulSets؛ برای برنامه‌های Stateful که به هویت پایدار نیاز دارند.
- **ماژول ۱۲ – Production:** سخت‌سازی محیط Production و برنامه‌ریزی ظرفیت.

## **۲۴. درس بعدی (Coming Next)**

حالا که با نحوه زمان‌بندی Podها توسط Scheduler آشنا شدید، در درس بعدی با Kubernetes API و Controllerها آشنا خواهید شد.

در آن درس یاد می‌گیرید که Control Plane چگونه تغییرات را زیر نظر می‌گیرد و وضعیت واقعی کلاستر را با وضعیت مطلوب (Desired State) هماهنگ می‌کند.

**پایان درس ۳**
</div>

<!-- mdindex-back-start -->
[⬅ بازگشت به فهرست](index.md)
<!-- mdindex-back-end -->
