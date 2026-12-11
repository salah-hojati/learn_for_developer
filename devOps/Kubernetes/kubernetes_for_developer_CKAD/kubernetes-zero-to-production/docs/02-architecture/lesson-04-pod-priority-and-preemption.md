
---
title: Lesson 4 - Pod Priority and Preemption
module: 02 Architecture
lesson: 4
status: Complete
tags: [kubernetes, scheduling, priority, preemption, priorityclass, victim, graceful-termination]
---

# Lesson 17 - Pod Priority and Preemption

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

- Explain how Kubernetes decides which Pods to evict when a node is full.
- Describe what a PriorityClass is and how to assign it to a Pod.
- Explain the mechanics of Preemption: killing lower-priority Pods to make room for higher-priority ones.
- Intentionally exhaust cluster resources and watch a high-priority Pod kill a low-priority Pod.

## Prerequisites

- Completion of Lessons 1 through 16.
- A running kind cluster (ideally the multi-node cluster from Lesson 3).
- kubectl installed and configured.

## Real-world Motivation

### The Blocked VIP

Imagine you have a cluster running at 95% capacity. 5% of the resources are consumed by a low-priority background data analytics job. Suddenly, a traffic spike hits your production API. The Horizontal Pod Autoscaler (HPA) tries to scale up the API by adding a new Pod. Because the cluster is technically full, the kube-scheduler leaves the critical API Pod in Pending. The API cannot handle the traffic, and users experience timeouts. Meanwhile, the low-priority analytics job continues running happily, oblivious to the production outage.

### Why This Exists

Kubernetes needed a way to prioritize workloads. By using PriorityClasses, you can tell the scheduler: "If the cluster is full, it is acceptable to kill the low-priority analytics job to make room for the critical production API." This allows companies to run clusters at 100% capacity by filling the "gaps" with sacrificial batch jobs, maximizing cloud cost efficiency.

### Real Company Examples

**Yelp:** Yelp runs massive data processing pipelines. The pipeline pods have a very low PriorityClass. During the day, when user traffic increases and the core web services need to scale up, Kubernetes automatically preempts the data pipelines. The web services scale up instantly, and the pipelines just resume at night when traffic drops.

## Core Concepts

### Explain Like I'm 12

Imagine a lifeboat on a sinking ship. There is only room for 5 people. If a VIP (like the captain) arrives and the boat is full, a regular passenger is forced to get out of the boat so the VIP can sit down. The VIP has a higher priority.

### Explain Like I'm a Junior Engineer

A PriorityClass is a Kubernetes object that assigns a numeric priority to a Pod (e.g., 1000000). When the Scheduler tries to place a Pod and no nodes have enough resources, the Scheduler looks at the Pending Pod's priority. If it is higher than running Pods, the Scheduler will evict (kill) the lower-priority running Pods to free up space. This is called Preemption.

### Explain Technically

- **PriorityClass:** A cluster-scoped object mapping a name to an integer priority.
- **Preemption:** The kube-scheduler's two-phase process for high-priority Pending Pods:
  1. It finds nodes where low-priority Pods can be victims.
  2. It triggers the API Server to send DELETE requests for those victim Pods.
- **preemptionPolicy:** `PreemptLowerPriority` (default) or `Never`.

### How Kubernetes Implements It Internally

The kube-scheduler scores all nodes. If a node doesn't have enough capacity for the incoming Pod, the scheduler checks if evicting one or more lower-priority Pods on that node would free up enough resources. If so, it nominates the node for the high-priority pod and sends DELETE requests to the API Server for the victim Pods. The victims are given a `gracePeriodSeconds` to terminate.

### Why Kubernetes Was Designed That Way

Kubernetes was designed to allow cluster overcommitment. By filling nodes with low-priority "sacrificial" workloads, you maximize resource utilization. When critical workloads need space, the scheduler automatically makes room by evicting the low-priority workloads.

## Architecture

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
[ New Pod: High Priority (VIP) ] -> Scheduler: "No nodes have enough CPU!"
   |
   v
[ Preemption Phase ]
   |
   +---> Looks at Node A: Has 3 low-priority pods. If I kill 1, the VIP fits!
   |
   v
[ API Server ] -> Deletes the 1 low-priority Pod (Victim)
   |
   v
[ Scheduler ] -> Binds the High Priority VIP Pod to Node A
```

</div>


### Terminology

| Term | Definition |
|------|------------|
| PriorityClass | A cluster-scoped object that assigns an integer priority value to a Pod. |
| Preemption | The act of terminating lower-priority Pods to free up resources for a higher-priority Pod. |
| Victim | The Pod that is killed during the preemption process. |
| globalDefault | A boolean field on a PriorityClass. If true, any Pod without a specified priority uses this class. |

### How It Works Internally

1. You create a PriorityClass named `high-priority` with `value: 1000000`.
2. You create a PriorityClass named `low-priority` with `value: 100`.
3. You deploy a Pod with `priorityClassName: low-priority`. It schedules successfully.
4. The cluster fills up to 100% capacity.
5. You deploy a Pod with `priorityClassName: high-priority`.
6. The Scheduler tries to find a node. All nodes are full.
7. The Scheduler enters the Preemption phase. It looks for nodes where the sum of lower-priority Pod requests is greater than or equal to the high-priority Pod's request.
8. It finds a node with a low-priority Pod. It nominates this node.
9. The Scheduler sends a DELETE request to the API Server for the low-priority Pod.
10. The API Server deletes the victim Pod. The ReplicaSet (if any) will try to recreate it, but it will stay Pending because the high-priority Pod took the resources.
11. The high-priority Pod is bound to the node and starts.

### Step-by-Step Workflow

1. Admin creates PriorityClasses for the cluster.
2. Developer deploys an app, specifying `priorityClassName: high-priority`.
3. If the cluster has space, the Pod schedules normally.
4. If the cluster is full, the Scheduler finds victims.
5. Victims are deleted.
6. High-priority Pod is scheduled.

### Lifecycle

| State | Description |
|-------|-------------|
| Creation | PriorityClass is created. Pods reference it. |
| Scheduling | Normal scheduling if resources are available. |
| Preemption | Triggered when a higher-priority Pod is Pending and lower-priority Pods can be sacrificed. |
| Deletion | PriorityClass is deleted. Existing Pods keep their priority, but new Pods cannot use the class. |

### QoS vs PriorityClass

| Feature | QoS Class | PriorityClass |
|---------|-----------|---------------|
| What it controls | Which Pod dies when a Node runs out of memory (Eviction). | Which Pod gets killed by the Scheduler to make room for a better Pod. |
| Trigger | Node Memory/Disk Pressure. | Cluster is full, new Pod is Pending. |
| Mechanism | Kubelet kills BestEffort first. | Scheduler deletes lowest priority victims. |
| Scope | Pod resource requests/limits. | Integer value in PriorityClass. |

### Common Myths

| Myth | Fact |
|------|------|
| "Preemption is the same as OOMKilling." | False. OOMKilling is a kernel-level action triggered by a container exceeding its memory limit. Preemption is a scheduler-level action triggered by a high-priority Pod needing space in the cluster. |
| "If I give my Pod a high priority, it will run faster." | False. Priority only affects scheduling order and victim selection. Once running, the CPU/Memory limits dictate performance, not the PriorityClass. |

## ASCII Diagrams

Mental Model: A VIP line at a club. The club (Node) is full. A VIP arrives (High Priority Pod). The bouncer (Scheduler) kicks out a regular guest (Low Priority Pod) to let the VIP in.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
[ Node (CPU Capacity: 2 cores) ]
   - Pod A (Low Priority, Request: 1 core)
   - Pod B (Low Priority, Request: 1 core)
   (Node is 100% full)

[ New Pod C (High Priority, Request: 1 core) arrives ]
   |
   v
[ Scheduler: "Node is full. Can I evict victims?" ]
   |
   v (Kills Pod B)
[ Pod C is scheduled and starts running ]
```

</div>


## Hands-on

### Objective

Create a low-priority app that fills up the cluster, and then deploy a high-priority app that kicks the low-priority app out.

**Note:** This lab assumes a 2-worker-node Kind cluster. Each worker node typically has ~2 CPU cores available. We will request 1 core per pod to fill them up.

### Step 1: Create Priority Classes

Create `priority.yaml`:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```yaml
apiVersion: scheduling.k8s.io/v1
kind: PriorityClass
metadata:
  name: high-priority
value: 1000000
globalDefault: false
description: "Critical apps that must schedule."
---
apiVersion: scheduling.k8s.io/v1
kind: PriorityClass
metadata:
  name: low-priority
value: 100
globalDefault: false
description: "Background batch jobs."
```

</div>


**Field Explanation:**

- `value`: The integer priority. 1000000 > 100.
- `globalDefault: false`: We don't want this applied to every pod in the cluster automatically.

Apply it:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl apply -f priority.yaml
```

</div>


### Step 2: Fill the Cluster with Low-Priority Pods

Create `low-app.yaml`:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: low-priority-app
spec:
  replicas: 4
  selector:
 matchLabels:
   app: low
  template:
 metadata:
   labels:
  app: low
 spec:
   priorityClassName: low-priority
   containers:
   - name: app
  image: busybox:latest
  command: ["sleep", "3600"]
  resources:
 requests:
   cpu: "1000m"
```

</div>


**Field Explanation:**

- `priorityClassName`: Links the Pod to the PriorityClass.
- `requests.cpu: "1000m"`: We request a large chunk of CPU so the cluster fills up quickly.

Apply it and wait for the pods to run:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl apply -f low-app.yaml
kubectl get pods -l app=low -o wide
```

</div>


(You should see 4 pods running, spread across the 2 worker nodes).

### Step 3: Deploy the High-Priority VIP Pod

Create `high-app.yaml`:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```yaml
apiVersion: v1
kind: Pod
metadata:
  name: high-priority-vip
  labels:
 app: high
spec:
  priorityClassName: high-priority
  containers:
  - name: app
 image: busybox:latest
 command: ["sleep", "3600"]
 resources:
   requests:
  cpu: "1000m"
```

</div>


Apply it:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl apply -f high-app.yaml
```

</div>


### Step 4: Investigate the Preemption

Wait about 5-10 seconds, then run:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl get pods -l app=high
kubectl get pods -l app=low
```

</div>


**Your Task:**

- Did the `high-priority-vip` pod successfully start running?
- What happened to the `low-priority-app` pods? Did the replica count drop, or did one of the pods get deleted/replaced?
- Run `kubectl describe pod high-priority-vip` and look at the Events section. What does the message say about preemption and the victims?

(Answer: 1. Yes. 2. One low-priority pod was deleted. The ReplicaSet tries to recreate it to maintain 4 replicas, but the new pod stays Pending because the VIP took the CPU. 3. The events show `Preempted` and list the victim pod name).

### Step 5: Cleanup

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl delete pod high-priority-vip
kubectl delete deployment low-priority-app
kubectl delete priorityclass high-priority low-priority
```

</div>


## Commands

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
# Lists all PriorityClasses in the cluster
kubectl get priorityclasses

# Look for Preempted events to see if a pod was a victim or an aggressor
kubectl describe pod <name>

# Check which PriorityClass a Pod uses
kubectl get pod <name> -o yaml | grep priorityClassName

# Check PriorityClass details
kubectl get priorityclass <name> -o yaml
```

</div>


## YAML Explanation

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```yaml
apiVersion: scheduling.k8s.io/v1
kind: PriorityClass
metadata:
  name: high-priority
value: 1000000
globalDefault: false
description: "Critical apps that must schedule."
---
apiVersion: apps/v1
kind: Deployment
metadata:
  name: low-priority-app
spec:
  replicas: 4
  selector:
 matchLabels:
   app: low
  template:
 metadata:
   labels:
  app: low
 spec:
   priorityClassName: low-priority
   containers:
   - name: app
  image: busybox:latest
  command: ["sleep", "3600"]
  resources:
 requests:
   cpu: "1000m"
```

</div>


### Field-by-Field Explanation

- `PriorityClass.value`: The integer priority. Higher = more important.
- `PriorityClass.globalDefault`: If true, any Pod without a priority uses this class.
- `Deployment.spec.template.spec.priorityClassName`: Links the Pod to the PriorityClass.
- `resources.requests.cpu`: The CPU request that determines how much space the Pod needs.

## Production Notes

- **Don't make everything high priority:** If every app is high priority, preemption stops working, and you just end up with Pods stuck in Pending. Reserve high priority for critical services (payment gateways, core APIs).
- **Use `preemptionPolicy: Never` cautiously:** If you want a Pod to jump to the front of the scheduling queue but NOT kill other Pods, use this policy. It will still prioritize the Pod when a node frees up naturally.
- **Set Grace Periods:** If your low-priority batch jobs need time to save state before dying, ensure their `terminationGracePeriodSeconds` is high enough. However, the scheduler might force-kill them if the high-priority Pod waits too long.

### When to Use / When NOT to Use

**Use PriorityClasses when:**

- Separating critical system components from user applications.
- Running background batch jobs on the same nodes as production apps (the batch jobs get preempted during traffic spikes).
- Prioritizing development environments (e.g., Prod > Staging > Dev on a shared cluster).

**Avoid strict preemption when:**

- Batch jobs cannot be interrupted. If losing progress on a 4-hour job is unacceptable, do not run it as a preemptible low-priority pod.

### Performance and Security Considerations

**Performance:** Preemption is a relatively expensive calculation for the Scheduler. In massive clusters (1,000+ nodes), complex priority rules can slow down scheduling.

**Security:** If a developer can create a PriorityClass with a value higher than the system Pods, they could preempt CoreDNS or the API Server. Restrict PriorityClass creation to cluster admins using RBAC.

## Best Practices

- Reserve high priority for critical services only.
- Use `preemptionPolicy: Never` for non-critical but time-sensitive workloads.
- Set appropriate `terminationGracePeriodSeconds` for batch jobs.
- Restrict PriorityClass creation to cluster admins.
- Monitor preemption events with `kubectl describe pod`.

## Common Mistakes

| Mistake | Why It Happens | How to Avoid It |
|---------|----------------|-----------------|
| Giving high priority to batch jobs | Not understanding preemption | Reserve high priority for critical services |
| Forgetting `globalDefault` | Assuming all Pods need explicit priority | Set a reasonable globalDefault for most workloads |
| PDBs blocking preemption | Confusing voluntary vs involuntary disruptions | PDBs protect against voluntary disruptions; preemption can bypass them |
| All apps high priority | Trying to make everything important | Reserve high priority for truly critical services |

## Troubleshooting

**Symptom: High-priority Pod stays Pending despite low-priority Pods running**

Cause: The low-priority Pods have the same or higher priority.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl get pod <name> -o yaml | grep priorityClassName
kubectl get priorityclass <name> -o yaml | grep value
```

</div>


Fix: Ensure the low-priority Pods actually have a lower priority value.

**Symptom: Preemption not happening**

Cause: `preemptionPolicy: Never` is set.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl get priorityclass <name> -o yaml | grep preemptionPolicy
```

</div>


Fix: Change `preemptionPolicy` to `PreemptLowerPriority` if you want preemption.

**Symptom: Victim Pod not being recreated**

Cause: The ReplicaSet is trying to recreate it, but it stays Pending.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl get pods -l app=<low-priority-label>
```

</div>


Fix: This is expected behavior. The new low-priority Pod will stay Pending until resources are freed.

## Interview Questions

**Q: What is a PriorityClass in Kubernetes?**

A: A cluster-scoped object that maps a name to an integer priority value. It allows you to define the relative importance of a Pod.

**Q: What is Preemption?**

A: The process of terminating lower-priority Pods to free up node resources so a higher-priority Pending Pod can be scheduled.

**Q: What is the difference between QoS and PriorityClass?**

A: QoS dictates which Pods the Kubelet kills when a node runs out of memory. PriorityClass dictates which Pods the Scheduler kills to make room for a more important Pending Pod.

**Q: If a low-priority Pod is preempted, does its ReplicaSet try to recreate it?**

A: Yes. The ReplicaSet notices the Pod is gone and creates a new one. However, because the high-priority Pod took the freed resources, the new low-priority Pod will likely stay in Pending.

**Q: You have a cluster running at 100% capacity with background jobs. A critical API needs to scale up, but the new Pods are stuck in Pending. How do you fix this without adding more nodes?**

A: I would implement PriorityClasses. I would assign a high PriorityClass to the critical API Pods, and a low PriorityClass to the background jobs. When the API tries to scale, the Scheduler will preempt (kill) the low-priority jobs, allowing the API Pods to schedule immediately.

**Q: Is preemption triggered when a node runs out of memory?**

A: No. That's Eviction/OOMKill. Preemption is triggered by the Scheduler when a high-priority Pod needs space.

## Scenario Questions

**Scenario 1:** You have a cluster with production APIs and batch data processing jobs. How do you ensure the APIs always have resources?

A: I would create a `high-priority` PriorityClass for the APIs and a `low-priority` PriorityClass for the batch jobs. When the cluster is full and the APIs need to scale, the Scheduler will preempt the batch jobs.

**Scenario 2:** A developer wants their non-critical pod to have priority 1000000. How do you prevent this?

A: I would restrict PriorityClass creation to cluster admins using RBAC. Developers should not be able to create PriorityClasses.

**Scenario 3 (Mini Project - The Non-Preempting Queue):**

Create a PriorityClass named `queue-only` with `preemptionPolicy: Never` and a high value. Fill your cluster with default-priority pods. Deploy a pod using the `queue-only` class. Observe that it stays Pending (it jumps to the front of the scheduling queue) but does NOT kill the existing pods. Delete a default-priority pod manually. The `queue-only` pod should instantly schedule in the freed space.

## Quiz

1. What is a PriorityClass?
   - A. A Pod resource limit
   - B. A cluster-scoped object that assigns priority to Pods
   - C. A node label
   - D. A NetworkPolicy

2. What happens during preemption?
   - A. The kubelet kills Pods
   - B. The scheduler kills lower-priority Pods
   - C. The API server deletes Pods
   - D. The controller manager restarts Pods

3. What is the difference between QoS and PriorityClass?
   - A. They are the same
   - B. QoS is for memory eviction, PriorityClass is for scheduling
   - C. QoS is for scheduling, PriorityClass is for memory eviction
   - D. Neither affects Pod lifecycle

4. What is `preemptionPolicy: Never`?
   - A. Disables preemption entirely
   - B. The Pod won't kill other Pods but will be scheduled first when space opens
   - C. The Pod will always be preempted
   - D. The Pod cannot be deleted

5. Who should create PriorityClasses?
   - A. Developers
   - B. Cluster admins
   - C. The kubelet
   - D. The scheduler

Answers: 1-B, 2-B, 3-B, 4-B, 5-B.

## Revision

One-minute revision:

- PriorityClass = Integer value.
- Preemption = High priority kills low priority.
- Victim = The pod that gets killed.
- Don't make everything high priority.

Memory trick:

- **PriorityClass:** A VIP wristband at a concert.
- **Preemption:** The bouncer kicking a general-admission fan out of the front row so the VIP can sit down.

Key facts:

- PriorityClass = Priority value.
- Preemption = Scheduler kills low priority.
- Victim = Killed pod.
- QoS = Memory eviction.
- PriorityClass = Scheduling priority.

## Cheat Sheet

| Command | What it does |
|---------|--------------|
| `kubectl get priorityclasses` | Lists all PriorityClasses in the cluster |
| `kubectl describe pod <name>` | Look for Preempted events to see if a pod was a victim or an aggressor |

## References

- [Kubernetes Documentation: Pod Priority and Preemption](https://kubernetes.io/docs/concepts/scheduling-eviction/pod-priority-preemption/)
- [Kubernetes Documentation: PriorityClass](https://kubernetes.io/docs/reference/generated/kubernetes-api/v1.28/#priorityclass-v1-scheduling-k8s-io)
- [Kubernetes Documentation: Pod Disruption Budgets](https://kubernetes.io/docs/tasks/run-application/configure-pdb/)

## Standalone Diagrams

For a larger, reusable view of the concepts above, see these ASCII diagrams:

- [`02-scheduling-and-affinity.txt`](../../diagrams/02-scheduling-and-affinity.txt)  — 02 Scheduling And Affinity

## Related Lessons

- [Lesson 3 - Controlling Where Pods Run (Scheduling and Taints)](lesson-03-worker-node-architecture.md) - how the scheduler works.
- [Lesson 21 - Resource Management and the OOMKiller (Requests vs Limits)](../06-configuration/lesson-21-resource-requests-limits-and-quotas.md) - resource requests and limits.
- [Lesson 36 - Probes and Health Checks](../08-observability/lesson-26-probes-and-health-checks.md) - application health.

## Coming Next

Now that you understand how to prioritize workloads, the next lesson covers Storage — how to persist data in Kubernetes using Volumes, Persistent Volumes, and Storage Classes.
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">

# **درس ۱۷ – اولویت‌بندی Podها و پیش‌دستی (Pod Priority and Preemption)**

## **فهرست مطالب**

1. اهداف یادگیری
2. پیش‌نیازها
3. انگیزه و کاربرد در دنیای واقعی
4. مفاهیم اصلی
5. معماری
6. نمودارهای ASCII
7. تمرین عملی
8. دستورات
9. توضیح YAML
10. نکات محیط Production
11. بهترین روش‌ها
12. اشتباهات رایج
13. عیب‌یابی
14. سؤالات مصاحبه
15. سؤالات سناریومحور
16. آزمون
17. مرور
18. برگه تقلب (Cheat Sheet)
19. منابع
20. درس‌های مرتبط
21. درس بعدی

## **۱. اهداف یادگیری (Learning Objectives)**

در پایان این درس می‌توانید:

- توضیح دهید Kubernetes زمانی که منابع یک Node پر شده‌اند، چگونه تصمیم می‌گیرد کدام Podها حذف شوند.
- توضیح دهید `PriorityClass` چیست و چگونه آن را به یک Pod اختصاص می‌دهیم.
- سازوکار `Preemption` را توضیح دهید: حذف Podهای با اولویت پایین‌تر برای ایجاد فضا برای Podهای با اولویت بالاتر.
- منابع کلاستر را عمداً به اتمام برسانید و مشاهده کنید که چگونه یک Pod با اولویت بالا باعث حذف یک Pod با اولویت پایین می‌شود.

## **۲. پیش‌نیازها (Prerequisites)**

- تکمیل درس‌های ۱ تا ۱۶.
- داشتن یک کلاستر فعال `kind` (ترجیحاً کلاستر چندگرهی که در درس ۳ ساخته شد).
- نصب و پیکربندی `kubectl`.

## **۳. انگیزه و کاربرد در دنیای واقعی (Real-world Motivation)**

### **مشکل کاربر ویژه (The Blocked VIP)**

تصور کنید کلاستری دارید که ۹۵ درصد ظرفیت آن مصرف شده است.

۵ درصد باقی‌مانده منابع نیز توسط یک Job تحلیل داده با اولویت پایین مصرف می‌شود که در پس‌زمینه در حال اجراست.

ناگهان ترافیک ورودی به API محیط Production افزایش پیدا می‌کند.

ابزار `Horizontal Pod Autoscaler (HPA)` تلاش می‌کند با اضافه کردن یک Pod جدید، تعداد نمونه‌های API را افزایش دهد.

اما چون کلاستر عملاً پر شده است، `kube-scheduler`، Pod حیاتی API را در وضعیت `Pending` نگه می‌دارد.

در نتیجه API نمی‌تواند به ترافیک پاسخ دهد و کاربران با خطای Timeout مواجه می‌شوند.

در همین زمان، Job تحلیل داده با اولویت پایین بدون توجه به اختلالی که در سرویس Production ایجاد شده، همچنان به کار خود ادامه می‌دهد!

### **چرا این قابلیت وجود دارد؟ (Why This Exists)**

Kubernetes به مکانیزمی برای اولویت‌بندی Workloadها نیاز داشت.

با استفاده از `PriorityClass` می‌توانید به Scheduler بگویید:

«اگر کلاستر پر شده است، حذف Job تحلیل داده با اولویت پایین برای ایجاد فضا جهت اجرای API حیاتی محیط Production قابل قبول است.»

این قابلیت به شرکت‌ها اجازه می‌دهد کلاسترهای خود را با ظرفیت ۱۰۰ درصدی استفاده کنند و فضاهای خالی را با Jobهای پس‌زمینه‌ای پر کنند که در صورت نیاز می‌توان آن‌ها را حذف کرد.

به این ترتیب، بهره‌وری منابع افزایش پیدا می‌کند و هزینه‌های زیرساخت ابری کاهش می‌یابد.

### **نمونه‌هایی از شرکت‌های واقعی (Real Company Examples)**

**شرکت Yelp:**

شرکت Yelp از Pipelineهای بزرگ پردازش داده استفاده می‌کند.

Podهای مربوط به این Pipelineها دارای `PriorityClass` بسیار پایینی هستند.

در طول روز، زمانی که ترافیک کاربران افزایش پیدا می‌کند و سرویس‌های اصلی وب به منابع بیشتری نیاز دارند، Kubernetes به‌صورت خودکار Podهای پردازش داده را با استفاده از مکانیزم Preemption حذف می‌کند.

سرویس‌های وب می‌توانند افزایش ظرفیت پیدا کنند و Pipelineهای پردازش داده در زمان کاهش ترافیک، مثلاً در شب، دوباره اجرا شوند.

## **۴. مفاهیم اصلی (Core Concepts)**

### **توضیح ساده، مثل اینکه بخواهیم برای یک کودک ۱۲ ساله توضیح دهیم**

یک قایق نجات را تصور کنید که در حال حرکت از یک کشتی در حال غرق شدن است.

این قایق فقط ظرفیت ۵ نفر را دارد.

اگر یک شخص مهم (VIP)، مثلاً ناخدای کشتی، برسد و قایق پر باشد، یکی از مسافران عادی مجبور می‌شود از قایق خارج شود تا ناخدا بتواند سوار شود.

چرا؟

چون ناخدا اولویت بالاتری دارد.

### **توضیح برای یک مهندس تازه‌کار (Junior Engineer)**

`PriorityClass` یک آبجکت در Kubernetes است که یک مقدار عددی اولویت به Pod اختصاص می‌دهد؛ مثلاً:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
value: 1000000
```

</div>


زمانی که Scheduler تلاش می‌کند یک Pod را روی یکی از Nodeها قرار دهد، اما هیچ Nodeای منابع کافی ندارد، اولویت Pod در وضعیت `Pending` را بررسی می‌کند.

اگر اولویت این Pod از Podهای در حال اجرای روی Node بیشتر باشد، Scheduler می‌تواند Podهای با اولویت پایین‌تر را حذف کند تا منابع آزاد شوند.

به این فرایند `Preemption` گفته می‌شود.

### **توضیح فنی (Explain Technically)**

**PriorityClass:**

یک آبجکت در سطح کلاستر (`Cluster-scoped`) است که یک نام را به یک مقدار عددی اولویت متصل می‌کند.

**Preemption:**

فرایندی دو مرحله‌ای در `kube-scheduler` برای Podهای با اولویت بالا که در وضعیت `Pending` قرار دارند:

1. Scheduler، Nodeهایی را پیدا می‌کند که با حذف Podهای دارای اولویت پایین‌تر، امکان اجرای Pod جدید در آن‌ها فراهم می‌شود.
2. Scheduler از طریق API Server درخواست‌های `DELETE` را برای Podهای قربانی (Victim) ارسال می‌کند.

فیلد `preemptionPolicy` می‌تواند یکی از مقادیر زیر را داشته باشد:

- `PreemptLowerPriority`: مقدار پیش‌فرض؛ اجازه حذف Podهای با اولویت پایین‌تر را می‌دهد.
- `Never`: از حذف Podهای دیگر برای آزاد کردن منابع جلوگیری می‌کند.

### **Kubernetes این قابلیت را در داخل چگونه پیاده‌سازی می‌کند؟**

`kube-scheduler` امتیاز Nodeها را محاسبه می‌کند.

اگر یک Node ظرفیت کافی برای Pod جدید نداشته باشد، Scheduler بررسی می‌کند که آیا با حذف یک یا چند Pod با اولویت پایین‌تر می‌توان منابع کافی آزاد کرد یا خیر.

اگر این کار امکان‌پذیر باشد:

1. Scheduler آن Node را برای Pod با اولویت بالا نامزد می‌کند.
2. درخواست‌های `DELETE` برای Podهای قربانی به API Server ارسال می‌شوند.
3. Podهای قربانی فرصت دارند در مدت زمان مشخص‌شده توسط `gracePeriodSeconds` خاتمه پیدا کنند.

### **چرا Kubernetes به این شکل طراحی شده است؟**

Kubernetes به‌گونه‌ای طراحی شده که امکان استفاده بیش از حد بهینه از منابع کلاستر (Overcommitment) را فراهم کند.

با پر کردن Nodeها توسط Workloadهای کم‌اولویت و قابل حذف، می‌توان از منابع موجود حداکثر استفاده را کرد.

هر زمان که Workloadهای حیاتی به فضا نیاز داشته باشند، Scheduler به‌صورت خودکار با حذف Workloadهای کم‌اولویت، فضای موردنیاز را ایجاد می‌کند.

## **۵. معماری (Architecture)**

فرایند کلی به شکل زیر است:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
[ New Pod: High Priority (VIP) ]
 |
 v
[ Scheduler: "No nodes have enough CPU!" ]
 |
 v
  [ Preemption Phase ]
 |
 v
   +------------------------------+
   |                              |
   v                              |
[ بررسی Node A ]                  |
[ دارای 3 Pod کم‌اولویت ]         |
[ با حذف یکی، VIP جا می‌شود! ]    |
   |                              |
   v                              |
[ API Server ]                    |
[ حذف یک Pod کم‌اولویت (Victim) ] |
   |                              |
   v                              |
[ Scheduler ]                    |
[ اتصال Pod با اولویت بالا به Node A ]
```

</div>


### **اصطلاحات (Terminology)**

| اصطلاح          | تعریف                                                                                                                       |
| --------------- | --------------------------------------------------------------------------------------------------------------------------- |
| `PriorityClass` | آبجکتی در سطح کلاستر که یک مقدار عددی اولویت به Pod اختصاص می‌دهد.                                                          |
| `Preemption`    | فرایند خاتمه دادن به Podهای کم‌اولویت برای آزاد کردن منابع جهت اجرای Podهای با اولویت بالاتر.                               |
| `Victim`        | Podی که در فرایند Preemption حذف می‌شود.                                                                                    |
| `globalDefault` | یک فیلد Boolean در PriorityClass است. اگر مقدار آن `true` باشد، Podهایی که اولویت مشخصی ندارند از این کلاس استفاده می‌کنند. |

### **عملکرد داخلی (How It Works Internally)**

فرض کنید مراحل زیر اتفاق می‌افتد:

1. یک PriorityClass با نام `high-priority` و مقدار `1000000` ایجاد می‌کنید.
2. یک PriorityClass با نام `low-priority` و مقدار `100` ایجاد می‌کنید.
3. یک Pod با مقدار زیر ایجاد می‌کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

   ```
   priorityClassName: low-priority
   ```

</div>

   این Pod با موفقیت روی یکی از Nodeها اجرا می‌شود.
4. ظرفیت کلاستر به ۱۰۰ درصد می‌رسد.
5. یک Pod با مقدار زیر ایجاد می‌کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

   ```
   priorityClassName: high-priority
   ```

</div>

6. Scheduler تلاش می‌کند یک Node مناسب پیدا کند، اما تمام Nodeها پر هستند.
7. Scheduler وارد مرحله `Preemption` می‌شود.

   در این مرحله، Nodeهایی را بررسی می‌کند که با حذف Podهای کم‌اولویت، منابع کافی برای اجرای Pod جدید در آن‌ها آزاد می‌شود.
8. Scheduler یک Node دارای Pod کم‌اولویت پیدا می‌کند و آن را به‌عنوان Node نامزد انتخاب می‌کند.
9. Scheduler درخواست `DELETE` مربوط به Pod کم‌اولویت را به API Server ارسال می‌کند.
10. API Server، Pod قربانی را حذف می‌کند.

 اگر این Pod تحت مدیریت یک `ReplicaSet` باشد، ReplicaSet تلاش می‌کند یک Pod جدید ایجاد کند تا تعداد Replicaها به مقدار موردنظر برگردد.

 اما Pod جدید در وضعیت `Pending` باقی می‌ماند؛ زیرا Pod با اولویت بالا منابع آزادشده را مصرف کرده است.
11. در نهایت Pod با اولویت بالا به Node متصل می‌شود و شروع به اجرا می‌کند.

### **گردش کار مرحله‌به‌مرحله (Step-by-Step Workflow)**

1. مدیر کلاستر، PriorityClassهای موردنیاز را ایجاد می‌کند.
2. توسعه‌دهنده برنامه را Deploy می‌کند و در آن مقدار زیر را مشخص می‌کند:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

   ```
   priorityClassName: high-priority
   ```

</div>

3. اگر کلاستر فضای کافی داشته باشد، Pod به روش معمولی Schedule می‌شود.
4. اگر کلاستر پر باشد، Scheduler به دنبال Podهای قربانی می‌گردد.
5. Podهای قربانی حذف می‌شوند.
6. Pod با اولویت بالا Schedule می‌شود.

### **چرخه عمر (Lifecycle)**

| وضعیت      | توضیحات                                                                                                                    |
| ---------- | -------------------------------------------------------------------------------------------------------------------------- |
| Creation   | PriorityClass ایجاد می‌شود و Podها به آن ارجاع می‌دهند.                                                                    |
| Scheduling | اگر منابع کافی موجود باشند، Pod به‌صورت عادی Schedule می‌شود.                                                              |
| Preemption | زمانی فعال می‌شود که یک Pod با اولویت بالاتر در وضعیت Pending باشد و بتوان با حذف Podهای کم‌اولویت برای آن فضا ایجاد کرد.  |
| Deletion   | PriorityClass حذف می‌شود. Podهای موجود اولویت خود را حفظ می‌کنند، اما Podهای جدید دیگر نمی‌توانند از آن کلاس استفاده کنند. |

### **تفاوت QoS و PriorityClass**

| ویژگی                    | QoS Class                                                           | PriorityClass                                                           |
| ------------------------ | ------------------------------------------------------------------- | ----------------------------------------------------------------------- |
| چه چیزی را کنترل می‌کند؟ | مشخص می‌کند هنگام کمبود حافظه در Node، کدام Pod حذف شود (Eviction). | مشخص می‌کند Scheduler برای اجرای یک Pod مهم‌تر، کدام Pod را حذف کند.    |
| چه زمانی فعال می‌شود؟    | هنگام فشار بر حافظه یا دیسک Node                                    | زمانی که کلاستر پر است و Pod جدید در وضعیت Pending قرار دارد.           |
| مکانیزم                  | Kubelet ابتدا Podهای BestEffort را حذف می‌کند.                      | Scheduler، Podهای دارای کمترین اولویت را به‌عنوان قربانی انتخاب می‌کند. |
| محدوده                   | درخواست‌ها و محدودیت‌های منابع Pod                                  | مقدار عددی PriorityClass                                                |

### **باورهای اشتباه رایج (Common Myths)**

| باور اشتباه                                         | واقعیت                                                                                                                                                                                                                    |
| --------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| «Preemption همان OOMKilling است.»                   | اشتباه است. OOMKilling عملیاتی در سطح Kernel است که به دلیل عبور یک Container از محدودیت حافظه رخ می‌دهد. اما Preemption عملیاتی در سطح Scheduler است که به دلیل نیاز یک Pod با اولویت بالا به منابع کلاستر انجام می‌شود. |
| «اگر اولویت Pod را بالا ببرم، سریع‌تر اجرا می‌شود.» | اشتباه است. Priority فقط بر ترتیب زمان‌بندی و انتخاب Podهای قربانی تأثیر دارد. پس از شروع اجرا، محدودیت‌های CPU و Memory عملکرد Pod را تعیین می‌کنند، نه PriorityClass.                                                   |

## **۶. نمودارهای ASCII**

### **مدل ذهنی**

یک صف VIP در یک باشگاه را تصور کنید.

باشگاه (Node) پر شده است.

یک شخص VIP (Pod با اولویت بالا) وارد می‌شود.

مسئول ورودی (Scheduler) یک مشتری عادی (Pod با اولویت پایین) را بیرون می‌کند تا شخص VIP بتواند وارد شود.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
[ Node (CPU Capacity: 2 cores) ]

   - Pod A (Low Priority, Request: 1 core)
   - Pod B (Low Priority, Request: 1 core)

   (Node is 100% full)


[ New Pod C (High Priority, Request: 1 core) arrives ]
  |
  v
[ Scheduler: "Node is full. Can I evict victims?" ]
  |
  v
  (Kills Pod B)
  |
  v
[ Pod C is scheduled and starts running ]
```

</div>


## **۷. تمرین عملی (Hands-on)**

### **هدف (Objective)**

یک برنامه با اولویت پایین ایجاد می‌کنیم که منابع کلاستر را پر کند.

سپس یک برنامه با اولویت بالا Deploy می‌کنیم که باعث حذف برنامه کم‌اولویت شود.

**نکته:**

این آزمایش فرض می‌کند یک کلاستر Kind با ۲ Worker Node دارید.

هر Worker Node معمولاً حدود ۲ هسته CPU در اختیار دارد.

برای پر کردن ظرفیت Nodeها، در این تمرین برای هر Pod درخواست ۱ هسته CPU در نظر می‌گیریم.

### **مرحله اول: ایجاد PriorityClassها**

فایل زیر را ایجاد کنید:

`priority.yaml`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
apiVersion: scheduling.k8s.io/v1
kind: PriorityClass
metadata:
  name: high-priority
value: 1000000
globalDefault: false
description: "Critical apps that must schedule."
---
apiVersion: scheduling.k8s.io/v1
kind: PriorityClass
metadata:
  name: low-priority
value: 100
globalDefault: false
description: "Background batch jobs."
```

</div>


**توضیح فیلدها:**

- `value`: مقدار عددی اولویت است. مقدار `1000000` از `100` بزرگ‌تر است؛ بنابراین اولویت بالاتری دارد.
- `globalDefault: false`: نمی‌خواهیم این PriorityClass به‌صورت خودکار برای تمام Podهای کلاستر اعمال شود.

اکنون آن را اعمال کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl apply -f priority.yaml
```

</div>


### **مرحله دوم: پر کردن کلاستر با Podهای کم‌اولویت**

فایل زیر را ایجاد کنید:

`low-app.yaml`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
apiVersion: apps/v1
kind: Deployment
metadata:
  name: low-priority-app
spec:
  replicas: 4
  selector:
 matchLabels:
   app: low
  template:
 metadata:
   labels:
  app: low
 spec:
   priorityClassName: low-priority
   containers:
   - name: app
  image: busybox:latest
  command: ["sleep", "3600"]
  resources:
 requests:
   cpu: "1000m"
```

</div>


**توضیح فیلدها:**

- `priorityClassName`: Pod را به PriorityClass موردنظر متصل می‌کند.
- `requests.cpu: "1000m"`: مقدار زیادی CPU درخواست می‌کنیم تا کلاستر سریع‌تر پر شود.

نکته: مقدار `1000m` معادل یک هسته CPU است.

فایل را اعمال کنید و منتظر بمانید تا Podها اجرا شوند:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl apply -f low-app.yaml

kubectl get pods -l app=low -o wide
```

</div>


باید ۴ Pod در وضعیت `Running` مشاهده کنید که بین دو Worker Node توزیع شده‌اند.

### **مرحله سوم: Deploy کردن Pod با اولویت بالا (VIP)**

فایل زیر را ایجاد کنید:

`high-app.yaml`

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
apiVersion: v1
kind: Pod
metadata:
  name: high-priority-vip
  labels:
 app: high
spec:
  priorityClassName: high-priority
  containers:
  - name: app
 image: busybox:latest
 command: ["sleep", "3600"]
 resources:
   requests:
  cpu: "1000m"
```

</div>


اکنون آن را اعمال کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl apply -f high-app.yaml
```

</div>


### **مرحله چهارم: بررسی Preemption**

حدود ۵ تا ۱۰ ثانیه صبر کنید و سپس دستورات زیر را اجرا کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl get pods -l app=high

kubectl get pods -l app=low
```

</div>


**وظایف شما:**

1. آیا Pod با نام `high-priority-vip` با موفقیت شروع به اجرا کرده است؟
2. چه اتفاقی برای Podهای `low-priority-app` افتاده است؟ آیا تعداد Replicaها کاهش پیدا کرده یا یکی از Podها حذف و جایگزین شده است؟
3. دستور زیر را اجرا کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

   ```
   kubectl describe pod high-priority-vip
   ```

</div>

   بخش `Events` را بررسی کنید. پیام مربوط به Preemption و Podهای قربانی چه چیزی را نشان می‌دهد؟

**پاسخ:**

1. بله، Pod با اولویت بالا باید اجرا شود.
2. یکی از Podهای کم‌اولویت حذف می‌شود. ReplicaSet تلاش می‌کند آن را دوباره ایجاد کند تا تعداد Replicaها به ۴ برسد؛ اما Pod جدید در وضعیت `Pending` باقی می‌ماند، زیرا Pod VIP منابع CPU را اشغال کرده است.
3. در Eventها پیام `Preempted` نمایش داده می‌شود و نام Pod قربانی مشخص می‌شود.

### **مرحله پنجم: پاک‌سازی (Cleanup)**

برای حذف منابع ایجادشده، دستورات زیر را اجرا کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl delete pod high-priority-vip

kubectl delete deployment low-priority-app

kubectl delete priorityclass high-priority low-priority
```

</div>


## **۸. دستورات (Commands)**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
# نمایش تمام PriorityClassهای موجود در کلاستر
kubectl get priorityclasses

# بررسی Eventهای مربوط به Preempted
# برای تشخیص اینکه یک Pod قربانی بوده یا باعث حذف Pod دیگری شده است
kubectl describe pod <name>

# بررسی PriorityClass مورد استفاده یک Pod
kubectl get pod <name> -o yaml | grep priorityClassName

# بررسی جزئیات یک PriorityClass
kubectl get priorityclass <name> -o yaml
```

</div>


## **۹. توضیح YAML (YAML Explanation)**

### **نمونه PriorityClass**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
apiVersion: scheduling.k8s.io/v1
kind: PriorityClass
metadata:
  name: high-priority
value: 1000000
globalDefault: false
description: "Critical apps that must schedule."
```

</div>


### **نمونه Deployment با اولویت پایین**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
apiVersion: apps/v1
kind: Deployment
metadata:
  name: low-priority-app
spec:
  replicas: 4
  selector:
 matchLabels:
   app: low
  template:
 metadata:
   labels:
  app: low
 spec:
   priorityClassName: low-priority
   containers:
   - name: app
  image: busybox:latest
  command: ["sleep", "3600"]
  resources:
 requests:
   cpu: "1000m"
```

</div>


### **توضیح تک‌تک فیلدها (Field-by-Field Explanation)**

- `PriorityClass.value`:

  مقدار عددی اولویت است. هرچه مقدار بزرگ‌تر باشد، اولویت Pod بالاتر خواهد بود.
- `PriorityClass.globalDefault`:

  اگر مقدار آن `true` باشد، هر Podی که اولویت مشخصی نداشته باشد، از این PriorityClass استفاده می‌کند.
- `Deployment.spec.template.spec.priorityClassName`:

  Pod ایجادشده توسط Deployment را به PriorityClass موردنظر متصل می‌کند.
- `resources.requests.cpu`:

  مقدار CPU موردنیاز Pod را مشخص می‌کند و Scheduler با توجه به این مقدار تصمیم می‌گیرد آیا فضای کافی برای اجرای Pod وجود دارد یا خیر.

## **۱۰. نکات محیط Production**

### **همه‌چیز را با اولویت بالا اجرا نکنید**

اگر تمام برنامه‌ها اولویت بالا داشته باشند، Preemption عملاً کارایی خود را از دست می‌دهد و ممکن است Podها در وضعیت `Pending` باقی بمانند.

اولویت بالا را فقط برای سرویس‌های حیاتی مانند درگاه‌های پرداخت و APIهای اصلی استفاده کنید.

### **از preemptionPolicy: Never با احتیاط استفاده کنید**

اگر می‌خواهید یک Pod در صف زمان‌بندی اولویت بالاتری داشته باشد، اما باعث حذف Podهای دیگر نشود، از این Policy استفاده کنید.

در این حالت Pod همچنان هنگام آزاد شدن طبیعی منابع، نسبت به Podهای کم‌اولویت در اولویت قرار می‌گیرد.

### **Grace Period مناسب تعیین کنید**

اگر Jobهای پردازش داده با اولویت پایین به زمان نیاز دارند تا قبل از خاتمه، وضعیت خود را ذخیره کنند، مقدار `terminationGracePeriodSeconds` را به‌اندازه کافی بالا در نظر بگیرید.

با این حال، Scheduler ممکن است در صورت طولانی شدن انتظار Pod با اولویت بالا، فرایند خاتمه را با اجبار بیشتری پیش ببرد.

### **چه زمانی از PriorityClass استفاده کنیم و چه زمانی نکنیم؟**

**از PriorityClass استفاده کنید، زمانی که:**

- می‌خواهید اجزای حیاتی سیستم را از برنامه‌های معمولی کاربران جدا کنید.
- Jobهای پردازش داده را در کنار برنامه‌های Production روی یک Node اجرا می‌کنید و می‌خواهید هنگام افزایش ترافیک، Jobهای پس‌زمینه امکان حذف شدن داشته باشند.
- می‌خواهید محیط‌های توسعه را اولویت‌بندی کنید؛ مثلاً:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

  ```
  Production > Staging > Development
  ```

</div>


**از Preemption سخت‌گیرانه اجتناب کنید، زمانی که:**

- Jobهای پردازش داده قابل قطع شدن نیستند.
- از دست دادن پیشرفت یک Job چهار ساعته قابل قبول نیست.

در چنین شرایطی نباید آن Job را به‌عنوان یک Pod کم‌اولویت و قابل حذف اجرا کنید.

### **ملاحظات عملکرد و امنیت (Performance and Security Considerations)**

**عملکرد (Performance):**

محاسبات مربوط به Preemption برای Scheduler نسبتاً پرهزینه هستند.

در کلاسترهای بسیار بزرگ (بیش از ۱۰۰۰ Node)، قوانین پیچیده اولویت‌بندی می‌توانند باعث کند شدن فرایند زمان‌بندی شوند.

**امنیت (Security):**

اگر یک توسعه‌دهنده بتواند PriorityClass با مقداری بالاتر از Podهای سیستمی ایجاد کند، ممکن است بتواند باعث حذف Podهای حیاتی مانند CoreDNS یا API Server شود.

بنابراین، ایجاد PriorityClass باید از طریق RBAC به مدیران کلاستر محدود شود.

## **۱۱. بهترین روش‌ها (Best Practices)**

- اولویت بالا را فقط برای سرویس‌های حیاتی رزرو کنید.
- برای Workloadهایی که حیاتی نیستند اما زمان اجرای آن‌ها اهمیت دارد، از `preemptionPolicy: Never` استفاده کنید.
- برای Jobهای پردازش داده، مقدار مناسبی برای `terminationGracePeriodSeconds` تعیین کنید.
- ایجاد PriorityClass را به مدیران کلاستر محدود کنید.
- Eventهای مربوط به Preemption را با دستور زیر بررسی و پایش کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

  ```
  kubectl describe pod <name>
  ```

</div>


## **۱۲. اشتباهات رایج (Common Mistakes)**

| اشتباه                                   | دلیل رخ دادن                                               | راه جلوگیری                                                                             |
| ---------------------------------------- | ---------------------------------------------------------- | --------------------------------------------------------------------------------------- |
| اختصاص اولویت بالا به Jobهای پردازش داده | درک نکردن عملکرد Preemption                                | اولویت بالا را فقط به سرویس‌های حیاتی اختصاص دهید.                                      |
| فراموش کردن `globalDefault`              | تصور اینکه تمام Podها باید PriorityClass مشخصی داشته باشند | برای Workloadهای معمولی، یک مقدار پیش‌فرض منطقی در نظر بگیرید.                          |
| مسدود شدن Preemption توسط PDB            | اشتباه گرفتن اختلال‌های داوطلبانه و غیرداوطلبانه           | PDB از اختلال‌های داوطلبانه محافظت می‌کند؛ Preemption می‌تواند از این محدودیت عبور کند. |
| اختصاص اولویت بالا به تمام برنامه‌ها     | تلاش برای مهم جلوه دادن تمام برنامه‌ها                     | اولویت بالا را فقط برای برنامه‌هایی استفاده کنید که واقعاً حیاتی هستند.                 |

## **۱۳. عیب‌یابی (Troubleshooting)**

### **مشکل اول: Pod با اولویت بالا در وضعیت Pending باقی می‌ماند، در حالی که Podهای کم‌اولویت در حال اجرا هستند.**

**علت:**

Podهای کم‌اولویت در واقع دارای اولویت برابر یا بالاتر هستند.

**بررسی:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl get pod <name> -o yaml | grep priorityClassName

kubectl get priorityclass <name> -o yaml | grep value
```

</div>


**راه‌حل:**

اطمینان حاصل کنید که مقدار اولویت Podهای کم‌اولویت واقعاً کمتر است.

### **مشکل دوم: Preemption اتفاق نمی‌افتد.**

**علت:**

مقدار `preemptionPolicy: Never` تنظیم شده است.

**بررسی:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl get priorityclass <name> -o yaml | grep preemptionPolicy
```

</div>


**راه‌حل:**

اگر می‌خواهید Preemption انجام شود، مقدار Policy را به شکل زیر تغییر دهید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
preemptionPolicy: PreemptLowerPriority
```

</div>


### **مشکل سوم: Pod قربانی دوباره ایجاد نمی‌شود.**

**علت:**

ReplicaSet در حال تلاش برای ایجاد مجدد Pod است، اما Pod جدید در وضعیت `Pending` باقی می‌ماند.

**بررسی:**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl get pods -l app=<low-priority-label>
```

</div>


**راه‌حل:**

این رفتار طبیعی است.

Pod جدید با اولویت پایین تا زمانی که منابع آزاد نشوند، در وضعیت `Pending` باقی خواهد ماند.

## **۱۴. سؤالات مصاحبه (Interview Questions)**

### **سؤال ۱: PriorityClass در Kubernetes چیست؟**

**پاسخ:**

یک آبجکت در سطح کلاستر است که یک نام را به یک مقدار عددی اولویت متصل می‌کند.

این قابلیت امکان تعریف اهمیت نسبی Podها را فراهم می‌کند.

### **سؤال ۲: Preemption چیست؟**

**پاسخ:**

فرایند خاتمه دادن به Podهای با اولویت پایین‌تر برای آزاد کردن منابع Node است تا یک Pod با اولویت بالاتر که در وضعیت Pending قرار دارد، بتواند اجرا شود.

### **سؤال ۳: تفاوت QoS و PriorityClass چیست؟**

**پاسخ:**

QoS مشخص می‌کند که هنگام کمبود حافظه در یک Node، Kubelet کدام Podها را حذف کند.

اما PriorityClass مشخص می‌کند که Scheduler برای ایجاد فضا جهت اجرای یک Pod مهم‌تر، کدام Podها را حذف کند.

### **سؤال ۴: اگر یک Pod با اولویت پایین توسط Preemption حذف شود، آیا ReplicaSet تلاش می‌کند آن را دوباره ایجاد کند؟**

**پاسخ:**

بله.

ReplicaSet متوجه حذف شدن Pod می‌شود و یک Pod جدید ایجاد می‌کند.

اما چون Pod با اولویت بالا منابع آزادشده را مصرف کرده است، Pod جدید با اولویت پایین احتمالاً در وضعیت `Pending` باقی می‌ماند.

### **سؤال ۵: فرض کنید کلاستر با Jobهای پس‌زمینه به ظرفیت ۱۰۰ درصد رسیده است. یک API حیاتی نیاز دارد تعداد Podهای خود را افزایش دهد، اما Podهای جدید در وضعیت Pending باقی مانده‌اند. چگونه بدون اضافه کردن Node این مشکل را حل می‌کنید؟**

**پاسخ:**

از PriorityClass استفاده می‌کنم.

یک PriorityClass با اولویت بالا به Podهای API حیاتی اختصاص می‌دهم و یک PriorityClass با اولویت پایین به Jobهای پس‌زمینه اختصاص می‌دهم.

هنگامی که API تلاش می‌کند ظرفیت خود را افزایش دهد، Scheduler، Jobهای کم‌اولویت را با استفاده از Preemption حذف می‌کند و در نتیجه Podهای API می‌توانند اجرا شوند.

### **سؤال ۶: آیا زمانی که حافظه یک Node تمام می‌شود، Preemption فعال می‌شود؟**

**پاسخ:**

خیر.

این وضعیت مربوط به Eviction یا OOMKill است.

Preemption زمانی توسط Scheduler فعال می‌شود که یک Pod با اولویت بالا برای اجرا به منابع بیشتری نیاز داشته باشد.

## **۱۵. سؤالات سناریومحور (Scenario Questions)**

### **سناریو ۱: شما یک کلاستر دارید که APIهای محیط Production و Jobهای پردازش داده در آن اجرا می‌شوند. چگونه اطمینان حاصل می‌کنید که APIها همیشه به منابع موردنیاز دسترسی داشته باشند؟**

**پاسخ:**

یک PriorityClass با اولویت بالا برای APIها و یک PriorityClass با اولویت پایین برای Jobهای پردازش داده ایجاد می‌کنم.

زمانی که کلاستر پر باشد و APIها به منابع بیشتری برای افزایش ظرفیت نیاز داشته باشند، Scheduler، Jobهای پردازش داده را با استفاده از Preemption حذف می‌کند.

### **سناریو ۲: یک توسعه‌دهنده می‌خواهد برای Pod غیرحیاتی خود اولویت&#x20;**`1000000`**&#x20;تعیین کند. چگونه از این کار جلوگیری می‌کنید؟**

**پاسخ:**

ایجاد PriorityClass را با استفاده از RBAC به مدیران کلاستر محدود می‌کنم.

توسعه‌دهندگان نباید اجازه ایجاد PriorityClass داشته باشند.

### **سناریو ۳: پروژه کوچک – صف بدون Preemption (The Non-Preempting Queue)**

یک PriorityClass با نام `queue-only` ایجاد کنید که دارای مشخصات زیر باشد:

- مقدار اولویت بالا
- مقدار `preemptionPolicy: Never`

کلاستر خود را با Podهایی که از اولویت پیش‌فرض استفاده می‌کنند، پر کنید.

سپس یک Pod با استفاده از PriorityClass به نام `queue-only` ایجاد کنید.

مشاهده کنید که:

- Pod جدید در وضعیت `Pending` باقی می‌ماند.
- این Pod در صف زمان‌بندی اولویت بالاتری دارد.
- اما Podهای موجود را حذف نمی‌کند.

اکنون یکی از Podهای دارای اولویت پیش‌فرض را به‌صورت دستی حذف کنید.

Pod مربوط به `queue-only` باید بلافاصله در فضای آزادشده Schedule شود.

## **۱۶. آزمون (Quiz)**

### **سؤال ۱: PriorityClass چیست؟**

A. محدودیت منابع یک Pod

B. یک آبجکت در سطح کلاستر که به Podها اولویت اختصاص می‌دهد.

C. یک Label مربوط به Node

D. یک NetworkPolicy

### **سؤال ۲: هنگام Preemption چه اتفاقی می‌افتد؟**

A. Kubelet، Podها را حذف می‌کند.

B. Scheduler، Podهای دارای اولویت پایین‌تر را حذف می‌کند.

C. API Server، Podها را حذف می‌کند.

D. Controller Manager، Podها را Restart می‌کند.

### **سؤال ۳: تفاوت QoS و PriorityClass چیست؟**

A. هر دو یکسان هستند.

B. QoS برای Eviction مربوط به حافظه است و PriorityClass برای زمان‌بندی (Scheduling) استفاده می‌شود.

C. QoS برای Scheduling است و PriorityClass برای Eviction مربوط به حافظه استفاده می‌شود.

D. هیچ‌کدام بر چرخه عمر Pod تأثیر ندارند.

### **سؤال ۴: مقدار&#x20;**`preemptionPolicy: Never`**&#x20;به چه معناست؟**

A. Preemption را به‌طور کامل غیرفعال می‌کند.

B. این Pod باعث حذف Podهای دیگر نمی‌شود، اما وقتی فضا آزاد شود، با اولویت بالاتری Schedule خواهد شد.

C. این Pod همیشه توسط Podهای دیگر حذف می‌شود.

D. این Pod قابل حذف شدن نیست.

### **سؤال ۵: چه کسی باید PriorityClass ایجاد کند؟**

A. توسعه‌دهندگان

B. مدیران کلاستر (Cluster Admins)

C. Kubelet

D. Scheduler

### **پاسخ‌ها**

| سؤال | پاسخ صحیح |
| ---- | --------- |
| ۱    | B         |
| ۲    | B         |
| ۳    | B         |
| ۴    | B         |
| ۵    | B         |

## **۱۷. مرور (Revision)**

### **مرور یک‌دقیقه‌ای**

- `PriorityClass` = مقدار عددی اولویت
- `Preemption` = Pod با اولویت بالا باعث حذف Pod با اولویت پایین می‌شود.
- `Victim` = Podی که حذف می‌شود.
- به تمام برنامه‌ها اولویت بالا ندهید.

### **روش ساده برای به خاطر سپردن**

`PriorityClass` را مانند یک دستبند VIP در یک کنسرت تصور کنید.

`Preemption` مانند این است که مسئول سالن، یک تماشاگر عادی را از ردیف جلویی بیرون کند تا شخص VIP بتواند روی صندلی بنشیند.

### **نکات کلیدی**

- `PriorityClass` = مقدار اولویت
- `Preemption` = Scheduler، Pod کم‌اولویت را حذف می‌کند.
- `Victim` = Pod حذف‌شده
- `QoS` = Eviction مربوط به حافظه
- `PriorityClass` = اولویت زمان‌بندی

## **۱۸. برگه تقلب (Cheat Sheet)**

| دستور                         | کاربرد                                                                                         |
| ----------------------------- | ---------------------------------------------------------------------------------------------- |
| `kubectl get priorityclasses` | نمایش تمام PriorityClassهای موجود در کلاستر                                                    |
| `kubectl describe pod <name>` | بررسی Eventهای مربوط به Preempted برای تشخیص Pod قربانی یا Podی که باعث حذف Pod دیگری شده است. |

## **۱۹. منابع (References)**

- مستندات Kubernetes: Pod Priority and Preemption
- مستندات Kubernetes: PriorityClass
- مستندات Kubernetes: Pod Disruption Budgets

## **۲۰. درس‌های مرتبط (Related Lessons)**

- **درس ۳ – کنترل محل اجرای Podها (Scheduling and Taints):** نحوه عملکرد Scheduler.
- **درس ۲۱ – مدیریت منابع و OOMKiller (Requests vs Limits):** درخواست‌ها و محدودیت‌های منابع.
- **درس ۳۶ – Probes و Health Checks:** بررسی سلامت برنامه‌ها.

## **۲۱. درس بعدی (Coming Next)**

اکنون که با اولویت‌بندی Workloadها آشنا شدید، در درس بعدی به موضوع Storage می‌پردازیم.

در آن درس یاد می‌گیریم چگونه داده‌ها را در Kubernetes به‌صورت دائمی ذخیره کنیم.

مباحث اصلی درس بعدی عبارت‌اند از:

- `Volumes`
- `Persistent Volumes (PV)`
- `Storage Classes`

**پایان درس ۱۷ – Pod Priority and Preemption**
</div>

<!-- mdindex-back-start -->
[⬅ بازگشت به فهرست](index.md)
<!-- mdindex-back-end -->
