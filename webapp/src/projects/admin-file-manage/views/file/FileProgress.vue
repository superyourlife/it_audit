<template>
  <div class="progress-loader">
    <progress id="p" :value="_value" :max="max"></progress>
    <output v-if="showPercentage" for="p">{{ outValue }}</output>
  </div>
</template>

<script>
  export default {
    name: "KuiProgress",
    props: {
      max: {
        type: [String, Number],
        required: true,
        default: () => {
          return "100";
        },
      },
      value: {
        type: [String, Number],
        required: false,
        default: () => {
          return "0";
        },
      },
      float: {
        type: [String, Number],
        required: false,
        default: () => {
          return 0;
        },
      },
      showPercentage: {
        type: Boolean,
        required: false,
        default: true,
      },
    },
    data() {
      return {
        K: 5,
        outValue: "0",
        progressValue: 0,
      };
    },
    computed: {
      _value() {
        return this.progressValue ? this.progressValue : this.value;
      },
    },
    watch: {
      value(val) {
        this.outValue = this.progressValue = Number(val).toFixed(Number(this.float));
      },
    },
    created() {
      this.init();
    },
    mounted() {},
    methods: {
      init() {
        this._PRG = document.getElementById("p");
        this._OUT = document.querySelector("[for=p]");
        this.K = 5;
        this.TMAX = this.K * this.max;
      },
      load(t = 0) {
        if (t <= this.TMAX) {
          if (t % this.K === 0) {
            this.outValue = this.progressValue = t / this.K;
          }
          requestAnimationFrame(this.load.bind(this, t + (Math.random() > 0.5)));
        }
      },
    },
  };
</script>

<style lang="scss" scoped>
  #loader {
    width: 100%;
    display: flex;
    justify-content: center;
    align-items: center;
    flex-direction: column-reverse;
    color: #8aaaff;
    font: 2.5em sans-serif;
  }
  progress[value] {
    width: calc(100% - 50px);
    height: 0.5em;
    border: none;
    border-radius: 0.125em;
    background: #e6eeff;
    transition: all 0.2s;
  }
  progress[value]::-webkit-progress-bar {
    border: none;
    border-radius: 0.125em;
    background: #e6eeff;
  }
  progress[value]::-webkit-progress-value {
    border: none;
    border-radius: inherit;
    background: linear-gradient(90deg, #8aaaff, #fa8cff);
    transition: all 0.2s;
  }
  progress[value]::-moz-progress-bar {
    border: none;
    border-radius: inherit;
    background: linear-gradient(90deg, #8aaaff, #fa8cff);
    transition: all 0.2s;
  }
  progress[value]::-ms-fill {
    border: none;
    border-radius: inherit;
    background: linear-gradient(90deg, #8aaaff, #fa8cff);
    transition: all 0.2s;
  }
  output:not(:empty) {
    margin-left: 10px;
  }
  output:not(:empty):after {
    content: "%";
  }
</style>
