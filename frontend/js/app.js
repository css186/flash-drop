const { createApp } = Vue;

createApp({
    data() {
        return {
            title: 'FlashDrop Event Publisher',
            subtitle: 'Stage 2: Form binding with v-model',
            form: {
                name: '',
                commodityId: 1,
                originalPrice: 999,
                dropPrice: 599,
                totalStock: 100,
                status: 1,
                startTime: '',
                endTime: ''
            },
            submittedPayload: null
        };
    },
    methods: {
        submitForm() {
            this.submittedPayload = { ...this.form };
            console.log('Form submitted:', this.submittedPayload);
        }
    }
}).mount('#app');
