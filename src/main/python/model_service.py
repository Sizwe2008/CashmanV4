from flask import Flask, request, jsonify
import pandas as pd
from prophet import Prophet

app = Flask(__name__)

@app.route('/predict', methods=['POST'])
def predict():
    data = request.json
    df = pd.DataFrame({
        'ds': pd.to_datetime(data['dates']),
        'y': data['values']
    })

    model = Prophet()
    model.fit(df)
    future = model.make_future_dataframe(periods=data['months_to_predict'])
    forecast = model.predict(future)

    return jsonify({
        'predictions': forecast[['ds', 'yhat']].tail(data['months_to_predict']).to_dict('records')
    })

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5001)