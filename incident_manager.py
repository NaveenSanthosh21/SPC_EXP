import os
import boto3

def generate_incident(event, context):
    # Extract relevant information from the log event
    log_group = event['detail']['logGroup']
    log_stream = event['detail']['logStream']
    log_message = event['detail']['message']
    
    # Perform further processing or anomaly detection based on log data
    # Generate an incident in an incident management system
    incident_title = 'Anomaly Detected in Log Stream: {}'.format(log_stream)
    incident_description = 'Anomaly detected in log group: {}\nLog message: {}'.format(log_group, log_message)
    
    # Send the incident details to AWS Systems Manager Incident Manager (SSM Contacts)
    # Note: 'ssm-incidents' is the correct boto3 client name for AWS Incident Manager
    incident_management_service = boto3.client('ssm-incidents')
    
    # Trigger a response plan in AWS Incident Manager
    # A real response plan ARN is required on AWS to run this successfully
    response_plan_arn = os.environ.get('RESPONSE_PLAN_ARN', 'arn:aws:ssm-incidents::111111111111:response-plan/MockPlan')
    
    response = incident_management_service.start_incident(
        responsePlanArn=response_plan_arn,
        title=incident_title,
        triggerDetails={
            'source': 'LogAnomalyDetector',
            'rawData': incident_description
        }
    )
    
    return response

# Example execution with dummy mock data for offline testing
if __name__ == '__main__':
    # Mock AWS Lambda Event payload
    mock_event = {
        'detail': {
            'logGroup': '/aws/lambda/my-secure-api',
            'logStream': '2026/07/15/[$LATEST]abc123xyz',
            'message': 'CRITICAL ERROR: Unauthorized system file access attempt detected!'
        }
    }
    
    print("Simulating incident generation from log anomaly...")
    try:
        # This will fail unless your local environment has active AWS Credentials configured
        generate_incident(mock_event, None)
    except Exception as e:
        print(f"\nExecution simulated. (Boto3 connection skipped or failed: {e})")