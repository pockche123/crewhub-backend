
┌────────────────────────────────────────┬─────────────────────────────┐
│ Endpoint                               │ Purpose                     │
├────────────────────────────────────────┼─────────────────────────────┤
│ GET /api/workers                       │ List all workers            │
├────────────────────────────────────────┼─────────────────────────────┤
│ GET /api/workers/{id}                  │ Get worker detail           │
├────────────────────────────────────────┼─────────────────────────────┤
│ GET /api/clients                       │ List all clients            │
├────────────────────────────────────────┼─────────────────────────────┤
│ GET /api/jobs                          │ List all jobs               │
├────────────────────────────────────────┼─────────────────────────────┤
│ GET /api/jobs?status=OPEN              │ Filter jobs by status       │
├────────────────────────────────────────┼─────────────────────────────┤
│ GET /api/jobs/{id}                     │ Get job detail              │
├────────────────────────────────────────┼─────────────────────────────┤
│ PATCH /api/jobs/{id}/status            │ Update job status manually  │
├────────────────────────────────────────┼─────────────────────────────┤
│ GET /api/assignments/job/{jobId}       │ See who's assigned to a job │
├────────────────────────────────────────┼─────────────────────────────┤
│ GET /api/assignments/worker/{workerId} │ See a worker's assignments  │
└────────────────────────────────────────┴─────────────────────────────┘
│ GET /api/worker/me/assignments                │ See my assignments                 │
├───────────────────────────────────────────────┼────────────────────────────────────┤
│ POST /api/worker/me/jobs/{jobId}/claim        │ Claim a FIRST_CLAIM job            │
├───────────────────────────────────────────────┼────────────────────────────────────┤
│ PATCH /api/worker/me/assignments/{id}/respond │ Accept/decline a DIRECT assignment │

FIRST_CLAIM flow (default):

1. Admin: POST /api/jobs { ..., "assignmentMode": "FIRST_CLAIM" }
   ↓
2. System finds all eligible workers for that date
   ↓
3. All workers get WebSocket notification: "New job available!"
   ↓
4. Worker: POST /api/worker/me/jobs/{jobId}/claim
   ↓
5. First to claim → ACCEPTED, job → ASSIGNED (if slots filled)
   Too slow → "Job is fully claimed"

DIRECT flow (fallback):

1. Admin: POST /api/jobs { ..., "assignmentMode": "DIRECT" }
   ↓
2. No auto-broadcast
   ↓
3. Admin: GET /api/workers/available?date=...
   ↓
4. Admin: POST /api/assignments { jobId, workerId, assignedBy }
   ↓
5. Worker notified → accepts/declines within 30 min
  




- reputations for the workers from client pov. once the workers finish the job, the client can make comment and stars on the job.
- when no show, reduce reputation for the guy. 
- reputation depending on objective values - attendance, quality of the job. make objective criteria.
- based on rate the recommendations  will go high or low. 
- big orders project more than the job, milestones should be updated by the worker. 
- crm - which order was paid - integratoin with your service